
import socket
import math
from datetime import datetime

HOST = "0.0.0.0"
PORT = 5000

sock = socket.socket(socket.AF_INET, socket.SOCK_DGRAM)
sock.bind((HOST, PORT))

print("HapticDamage UDP Receiver")
print(f"Listening on {HOST}:{PORT}")

try:
    while True:
        data, addr = sock.recvfrom(1024)

        message = data.decode("utf-8", errors="replace")
        timestamp = datetime.now().strftime("%H:%M:%S.%f")
        parts = message.split(",")

        print(f"\n[{timestamp}] Packet from {addr}")
        print(f"Raw packet: {message}")

        if len(parts) != 5 or parts[0] != "DAMAGE":
            print("Invalid or unsupported packet format")
            continue

        try:
            damage = float(parts[1])
            damage_type = parts[2]
            intensity = int(parts[3])
            duration = int(parts[4])

            if not math.isfinite(damage):
                raise ValueError("Invalid damage")

            if damage < 0 or intensity < 0 or duration < 0:
                raise ValueError("Negative parameter")

            print(f"Damage:    {damage} HP")
            print(f"Type:      {damage_type}")
            print(f"Intensity: {intensity}")
            print(f"Duration:  {duration} ms")

        except ValueError:
            print("Invalid packet values")

except KeyboardInterrupt:
    print("\nReceiver stopped")

finally:
    sock.close()

