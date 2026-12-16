# Movies & Series 0.3.55

Adds an explicit verified primary-provider login refresh from Platinum Setup. Retains the combined-provider library and TV/wide-box remote improvements from 0.3.54. Only the primary provider login is replaced after confirmation and successful account verification. Additional providers remain available. Downloads, watchlist and profiles remain available.

Setup verifies the assigned VOD account before saving it, rechecks the expected saved account in the same preferences transaction, and waits for a fresh catalogue reload. The signed Setup caller is checked, Cancel is focused first, and status distinguishes failed verification from a saved login whose library refresh failed. Startup keeps existing logins. Credentials are not passed through launch intents.

The Clear Continue Watching remote fixes from 0.3.54 are retained, with the control preceding the other Library controls to match its visible position. Confirmation and active-profile isolation are retained.

Release checks and original upgrade identity are recorded in verification-0.3.55.json. Signed TV emulator checks use synthetic panel/VOD accounts. No customer account or physical Tanix was operated on. Player and VPN automatic sign-in are not included.
