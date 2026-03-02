import sys

def process_logs(file_path):
    ts_total = 0
    tj_total = 0
    count = 0

    try:
        with open(file_path, 'r') as f:
            for line in f:
                parts = line.split()
                if len(parts) == 2:
                    ts_total += int(parts[0])
                    tj_total += int(parts[1])
                    count += 1

        if count == 0:
            print("No data found in log file.")
            return

        # Calculate averages (Note: output is still in nanoseconds)
        print(f"Results for {count} queries:")
        print(f"Average TS: {ts_total / count:.2f} ns")
        print(f"Average TJ: {tj_total / count:.2f} ns")

    except FileNotFoundError:
        print("Log file not found.")

if __name__ == "__main__":
    if len(sys.argv) < 2:
        print("Usage: python log_processing.py <path_to_log_file>")
    else:
        process_logs(sys.argv[1])