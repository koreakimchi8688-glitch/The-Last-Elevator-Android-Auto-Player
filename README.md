# The Last Elevator - Safe Screen Capture Test

This prototype removes AccessibilityService entirely and does not request overlay permission.
It uses Android's system MediaProjection consent dialog, waits five seconds so the user can switch to the game, captures one frame, and stores it privately in the app cache. The user can view the captured frame in the app.

Not implemented: character/ghost recognition, transformation detection, automatic door decisions, or game taps.

Do not disable Play Protect or Android security features. Screen capture is user-consented and can be stopped by Android.
