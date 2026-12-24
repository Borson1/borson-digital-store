pip install opencv-python numpy
import cv2
import numpy as np
import random
import time

# Load girlfriend's photo
img = cv2.imread("gf_eyes.jpg")

if img is None:
    raise FileNotFoundError("gf_eyes.jpg not found!")

# Crop the eye area
h, w = img.shape[:2]
eyes = img[int(h * 0.28):int(h * 0.72),
           int(w * 0.04):int(w * 0.96)]

# Output screen size
W, H = 1100, 520

# Colors: white, pale yellow, soft green
palette = [
    (235, 240, 210),
    (190, 220, 170),
    (170, 210, 190),
    (220, 225, 180),
    (200, 215, 150)
]

def dot_art(source):
    frame = cv2.resize(source, (W, H))
    gray = cv2.cvtColor(frame, cv2.COLOR_BGR2GRAY)

    output = np.zeros((H, W, 3), dtype=np.uint8)

    for y in range(4, H, 9):
        for x in range(4, W, 9):
            brightness = gray[y, x]

            if brightness > 25:
                color = random.choice(palette)
                intensity = brightness / 255

                color = tuple(
                    int(c * intensity)
                    for c in color
                )

                cv2.circle(
                    output,
                    (x, y),
                    2,
                    color,
                    -1
                )

    return output

# Simulated natural blink
def blink_image(source):
    frame = source.copy()
    h, w = frame.shape[:2]

    # Eye region inside the cropped photo
    y1, y2 = int(h * 0.25), int(h * 0.78)

    eye_part = frame[y1:y2, :]

    # Close eyes by compressing the eye strip
    closed = cv2.resize(
        eye_part,
        (w, 3)
    )

    frame[y1:y2, :] = cv2.resize(
        closed,
        (w, y2-y1)
    )

    return frame

# Animation
next_blink = time.time() + random.uniform(3, 5)
blink_start = None
blink_duration = 0.22

while True:

    now = time.time()

    if blink_start is None and now >= next_blink:
        blink_start = now

    if blink_start is not None:
        progress = (now - blink_start) / blink_duration

        if progress >= 1:
            blink_start = None
            next_blink = now + random.uniform(3, 5)
            current = eyes.copy()
        else:
            current = blink_image(eyes)

    else:
        current = eyes.copy()

    screen = dot_art(current)

    cv2.imshow("HER EYES - DOT MATRIX", screen)

    key = cv2.waitKey(30) & 0xFF

    if key == ord('q'):
        break

cv2.destroyAllWindows()
