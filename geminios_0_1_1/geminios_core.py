"""
GeminiOS 0.1.1 - Core System & Window Manager
Inspired by early Chrome OS architecture, retaining original 0.1.1 component names.
"""

class SessionManager:
    def __init__(self, user="guest@geminios.local"):
        self.version = "0.1.1"
        self.user = user
        self.active = False

    def start_session(self):
        self.active = True
        print(f"[Session Manager] Booting GeminiOS {self.version} for {self.user}...")


class NetworkStateMachine:
    def __init__(self):
        self.state = "DISCONNECTED"
        self.ssid = None

    def connect(self, ssid="GeminiNet_WiFi7"):
        self.state = "CONNECTING"
        self.ssid = ssid
        self.state = "ONLINE"
        print(f"[Network State Machine] Connected to {self.ssid} ({self.state})")


class ExtensionDaemon:
    def __init__(self):
        self.loaded_extensions = ["Browser Core", "Local Shelf", "Dock Power Monitor"]

    def list_extensions(self):
        return self.loaded_extensions


class BrowserCore:
    def __init__(self):
        self.tabs = ["chrome://newtab", "geminios://dock-status"]

    def open_url(self, url):
        self.tabs.append(url)
        print(f"[Browser Core] Opened tab: {url}")


class LocalShelf:
    def __init__(self):
        self.pinned_apps = ["Browser Core", "Files", "Terminal", "Dock Utilities"]

    def render_shelf(self):
        print(f"[Local Shelf] Pinned: {' | '.join(self.pinned_apps)}")


if __name__ == "__main__":
    session = SessionManager()
    session.start_session()
    net = NetworkStateMachine()
    net.connect()
    ext = ExtensionDaemon()
    browser = BrowserCore()
    shelf = LocalShelf()
    shelf.render_shelf()
    print(f"[Extension Daemon] Active modules: {ext.list_extensions()}")
