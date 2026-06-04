import cv2
import time
import requests
from ultralytics import YOLO

# Configuration
API_URL = "http://localhost:8081/violations/auto"
# For demonstration, we'll use a small fast model
MODEL_NAME = "yolov8n.pt" 
# Traffic light simulation: Red for 5 seconds, Green for 5 seconds
RED_DURATION = 5
GREEN_DURATION = 5

# Video Source: 0 for webcam, or path to a video file
# You can replace this with a local video file like "traffic.mp4"
VIDEO_SOURCE = 0 

def main():
    print(f"Loading YOLO model ({MODEL_NAME})...")
    model = YOLO(MODEL_NAME)
    
    print(f"Opening video source: {VIDEO_SOURCE}")
    cap = cv2.VideoCapture(VIDEO_SOURCE)
    
    if not cap.isOpened():
        print("Error: Could not open video source.")
        return

    # To avoid spamming the API for the same vehicle
    # We will just keep track of the last time we sent a violation
    last_violation_time = 0
    violation_cooldown = 3 # seconds
    
    # State for traffic light
    light_state = "GREEN"
    last_toggle_time = time.time()
    
    # Define a horizontal stop line (Y-coordinate). Adjust based on camera view.
    # For a typical webcam (640x480), maybe line is at y=300
    stop_line_y = 300

    print("Starting video processing loop. Press 'q' to quit.")
    
    while True:
        ret, frame = cap.read()
        if not ret:
            print("End of video stream.")
            # If using a video file, we could loop it:
            # cap.set(cv2.CAP_PROP_POS_FRAMES, 0)
            # continue
            break
            
        # Traffic Light Simulation Logic
        current_time = time.time()
        if light_state == "GREEN" and current_time - last_toggle_time > GREEN_DURATION:
            light_state = "RED"
            last_toggle_time = current_time
        elif light_state == "RED" and current_time - last_toggle_time > RED_DURATION:
            light_state = "GREEN"
            last_toggle_time = current_time

        # Draw Traffic Light State
        color = (0, 0, 255) if light_state == "RED" else (0, 255, 0)
        cv2.putText(frame, f"LIGHT: {light_state}", (50, 50), cv2.FONT_HERSHEY_SIMPLEX, 1.5, color, 4)
        
        # Draw Stop Line
        height, width, _ = frame.shape
        cv2.line(frame, (0, stop_line_y), (width, stop_line_y), (0, 255, 255), 3)
        cv2.putText(frame, "STOP LINE", (10, stop_line_y - 10), cv2.FONT_HERSHEY_SIMPLEX, 0.6, (0, 255, 255), 2)

        # Run YOLO detection
        # classes=[2, 3, 5, 7] filters for cars, motorcycles, buses, trucks
        results = model(frame, classes=[2, 3, 5, 7], verbose=False)
        
        # Process detections
        for result in results:
            boxes = result.boxes
            for box in boxes:
                # Bounding box coordinates [x1, y1, x2, y2]
                x1, y1, x2, y2 = map(int, box.xyxy[0])
                conf = float(box.conf[0])
                cls = int(box.cls[0])
                
                # Draw bounding box
                cv2.rectangle(frame, (x1, y1), (x2, y2), (255, 0, 0), 2)
                
                # Check if vehicle has crossed the stop line
                # We check if the bottom edge of the vehicle (y2) is past the line
                # AND the top edge (y1) is above the line (so it's currently crossing)
                if y1 < stop_line_y and y2 > stop_line_y:
                    cv2.putText(frame, "CROSSING!", (x1, y1 - 10), cv2.FONT_HERSHEY_SIMPLEX, 0.8, (0, 165, 255), 2)
                    
                    # If the light is RED, it's a violation!
                    if light_state == "RED" and (current_time - last_violation_time > violation_cooldown):
                        print("🚨 VIOLATION DETECTED: Vehicle crossed red light!")
                        last_violation_time = current_time
                        
                        # Generate a fake license plate for demo
                        fake_plate = f"UP32 AI {int(current_time) % 9000 + 1000}"
                        
                        payload = {
                            "type": "Red light jump",
                            "description": "Auto-detected by CV Camera System. Confidence: {:.2f}".format(conf),
                            "location": "Sector 62 Camera 1",
                            "fineAmount": 2000.00,
                            "cameraId": "CAM-AI-01",
                            "vehicle": {
                                "licensePlate": fake_plate,
                                "vehicleType": "Car", # We could map YOLO cls to vehicle type
                                "ownerName": "Unknown (Auto-Capture)"
                            }
                        }
                        
                        try:
                            # Send to Spring Boot Backend
                            response = requests.post(API_URL, json=payload)
                            if response.status_code == 200:
                                print(f"✅ Successfully logged violation for {fake_plate} to TrafficEye Backend!")
                            else:
                                print(f"❌ Failed to log to backend. Status: {response.status_code}")
                        except Exception as e:
                            print(f"⚠️ Error connecting to backend: {e}")
                            
                        # Flash screen red for effect
                        overlay = frame.copy()
                        cv2.rectangle(overlay, (0, 0), (width, height), (0, 0, 255), -1)
                        cv2.addWeighted(overlay, 0.3, frame, 0.7, 0, frame)

        # Show the processed frame
        cv2.imshow("TrafficEye Video Tracker", frame)

        if cv2.waitKey(1) & 0xFF == ord('q'):
            break

    cap.release()
    cv2.destroyAllWindows()

if __name__ == "__main__":
    main()
