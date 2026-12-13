package app.eddy.browser.browser

import app.eddy.browser.R

internal enum class BrowserMediaCommand(val icon: Int, val label: Int) {
    PLAY(android.R.drawable.ic_media_play, R.string.media_play),
    PAUSE(android.R.drawable.ic_media_pause, R.string.media_pause),
    REWIND(R.drawable.ic_browser_rewind, R.string.media_rewind),
    FORWARD(R.drawable.ic_browser_forward, R.string.media_forward),
}

internal object BrowserMediaControls {
    fun dispatch(view: EddyWebView, command: BrowserMediaCommand, installedAtDocumentStart: Boolean) {
        val message = "window.postMessage({vedicMedia:'${command.name}'}, '*');"
        view.evaluateJavascript(if (installedAtDocumentStart) message else "$SCRIPT\n$message", null)
    }

    // Each document remembers only the players paused by its notification controls.
    const val SCRIPT = """
        (function() {
            if (window.__vedicMediaControlsInstalled) return;
            window.__vedicMediaControlsInstalled = true;
            const pausedByVedic = new WeakSet();

            window.addEventListener('message', function(event) {
                if (event.source !== window.parent) return;
                const command = event.data && event.data.vedicMedia;
                if (!['PLAY', 'PAUSE', 'REWIND', 'FORWARD'].includes(command)) return;

                for (const player of document.querySelectorAll('video,audio')) {
                    if (player.ended) continue;
                    switch (command) {
                        case 'PAUSE':
                            if (!player.paused) {
                                pausedByVedic.add(player);
                                player.pause();
                            }
                            break;
                        case 'PLAY':
                            if (pausedByVedic.has(player)) {
                                player.play().then(() => pausedByVedic.delete(player), () => {});
                            }
                            break;
                        case 'REWIND':
                        case 'FORWARD':
                            if ((!player.paused || pausedByVedic.has(player)) && player.seekable.length) {
                                const start = player.seekable.start(0);
                                const end = player.seekable.end(player.seekable.length - 1);
                                const offset = command === 'REWIND' ? -10 : 10;
                                player.currentTime = Math.max(start, Math.min(end, player.currentTime + offset));
                            }
                            break;
                    }
                }
                for (let i = 0; i < window.frames.length; i++) {
                    window.frames[i].postMessage({vedicMedia: command}, '*');
                }
            });
        })();
    """
}
