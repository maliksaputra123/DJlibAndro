# DJ Crate — Desktop Application

A companion desktop tool for `djlibandro` to import exported `.djcrate` files, preview tagged tracks, and open download links in browser tabs.

## Requirements
- Windows 10/11 (x64)
- Python 3.10+ (tested on Python 3.14.7)
- Microsoft Edge WebView2 runtime
- `pywebview==6.2.1`

## Setup & Running
1. Install dependencies:
   ```powershell
   pip install -r requirements.txt
   ```
2. Run the application:
   ```powershell
   python app/main.py
   ```

## Running Tests
Run unit tests from the `desktop/` directory:
```powershell
python -m unittest discover tests
```
