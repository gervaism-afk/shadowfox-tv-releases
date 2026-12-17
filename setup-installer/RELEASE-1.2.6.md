# Platinum Setup 1.2.6

Adds verified client login handoffs for Platinum Player and Ultimate VPN alongside Movies & Series. Each app has its own remote-focusable Refresh client login control, and completed automatic installation offers all assigned client sign-ins.

Player verifies the assigned live TV account before saving it. A fresh empty library can import its approved account; existing local providers and viewing data remain saved. Refresh requires confirmation and updates only the Setup-managed account. Failed or expired account verification preserves saved accounts.

VPN requires confirmation before filling an empty sign-in form and submitting the app's normal Sign in action. Existing sessions and nonempty forms are preserved. Setup reports submitted separately from successful authentication. Android's VPN connection permission remains explicit.

The signed eight-app catalogue includes Player1.2.145, Movies & Series0.3.56 and Ultimate VPN1.2.16; Mail remains excluded. Original app signing identities and installed data are retained.

Signed TV handoff checks use synthetic accounts on an owned emulator. Player's valid, expired and cancelled flows, fresh import and same-data upgrade were checked. VPN's cancellation, synthetic form submission without Internet permission, and nonempty-form preservation were checked; successful live VPN authentication and tunnel connection were not verified. The VPN authentication binaries, Flutter assets and native libraries are unchanged.
