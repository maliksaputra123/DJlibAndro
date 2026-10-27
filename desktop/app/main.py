import os
import sys
import webview

class Api:
    def __init__(self):
        pass

def main():
    base_dir = os.path.dirname(os.path.abspath(__file__))
    web_dir = os.path.join(base_dir, '..', 'web')
    index_path = os.path.join(web_dir, 'index.html')

    api = Api()
    window = webview.create_window(
        title='DJ Crate',
        url=f'file://{os.path.abspath(index_path)}',
        js_api=api,
        width=1080,
        height=720,
        min_size=(800, 500),
        background_color='#000000'
    )
    webview.start(gui='edgechromium', debug=False)

if __name__ == '__main__':
    main()
