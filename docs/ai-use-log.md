# AI Use Log

AI use by each member, from Milestone 3 to the final submission.

| Member | AI tool | What it was used for | Files affected | How the output was checked |
|---|---|---|---|---|
| Samar Alasmakh | ChatGPT, Claude | Drafted MyExchangesScreen & SenderProfileScreen layouts from Figma; combined all team screens into Routes.kt & MahartiNavGraph.kt. | MyExchangesScreen.kt, SenderProfileScreen.kt, Routes.kt, MahartiNavGraph.kt, Theme.kt | Verified every screen in Android Studio Preview against Figma frames and tested all 15 routes and Back stack behavior on emulator. |
| Maisa Ziyad Alzahrani | Gemini, Claude | Drafted Search, Filters, and Forgot Password Compose UI layouts from Figma; verified Screen-to-Data mappings. | SearchScreen.kt, FiltersScreen.kt, ForgotPasswordScreen.kt | Checked spacing, Maharti theme colors, SavedStateHandle filter passing, and navigation callbacks against Figma. |
| Monera Alhajri | Gemini, Claude | Generated initial Compose UI for LoginScreen, BottomNavigationBar, and NotificationsScreen. | LoginScreen.kt, LoginViewModel.kt, BottomNavigationBar.kt, NotificationsScreen.kt | Tested login state flow, removed unused imports, and verified bottom bar tab switching and unread dot states. |
| Haya Alamri | ChatGPT, Claude | Drafted Exchange Skills and Session Scheduling Compose layouts and split them into modular screen files. | ExchangeSkillsScreen.kt, SessionSchedulingScreen.kt, MahartiExchangeFlow.kt | Updated package names, added Navigation Compose dependencies, and tested slot selection and request states. |
| Lyan Alzahrani | Gemini | Unified theme color tokens, FlowRow skill chips, and padding across ReceiverProfileScreen and ReviewExchangeScreen. | ReceiverProfileScreen.kt, ReviewExchangeScreen.kt | Tested star rating selection, validation error clearing, and layout spacing in Android Studio Preview. |
| Lena Ahmed Alghamdi | Gemini | Generated initial Compose layouts for HomeScreen (banner, categories, recommended cards) and BuildProfileScreen (skill chips). | HomeScreen.kt, BuildProfileScreen.kt | Replaced hardcoded colors with MahartiTheme tokens, wired search surface click navigation, and verified chip states. |
| Reyouf Alshehri | Gemini | Drafted SignUpScreen (major dropdown, fields) and ExchangeRequestReceiverScreen (accept/decline cards) layouts. | SignUpScreen.kt, ExchangeRequestReceiverScreen.kt | Fixed package declarations, removed redundant wrappers, and verified @Preview and accept/decline confirmation states. |
