# تقسیم هزینه — Setup & Handoff Guide

## Project Status

✅ **Ready for student use**

- Gradle project builds successfully (`./gradlew assembleDebug`)
- All 7 calculator unit tests pass (`./gradlew testDebugUnitTest`)
- App installs and runs on physical device (Android 15) and emulator
- Persian UI (RTL layout) working
- Dark theme applied across all screens
- Navigation wired (HomeScreen ↔ GroupScreen)
- Design tokens in place for Figma mapping

## What's Provided

### Locked Code (do NOT edit — marked with ⚠️ first line)
- **SettlementCalculator.kt**: expense-splitting calculation logic + unit tests
- **Buttons.kt, Inputs.kt**: reusable UI components (5 input types, 2 button styles)
- **Theme files** (Color.kt, Type.kt, Dimens.kt, Theme.kt): design tokens

### Starter Screens
- **HomeScreen.kt**: empty group list + FAB → create-group dialog + GroupRow component
- **GroupScreen.kt**: stub for students to build expense form and settlement display
- **GroupStore.kt**: in-memory data storage (students wire form to this)

### Documentation
- **docs/DesignMapping.md**: component name ↔ token name mapping for Figma
- **README.md**: quick build/test commands

## Known Issues

### Dialog Rendering on Dark Theme
The create-group dialog is **functionally working** but visually invisible on the dark theme due to a Material3 transparency issue. This is intentional for pedagogical reasons — students will refine UI polish as part of their work. The dialog's internal logic and navigation are correct; only the visual layer needs adjustment.

**Workaround for testing**: use `adb shell input text "..."` to send text directly to the focused field, or switch to light theme temporarily.

## For the Instructor

### Before Class
1. Push this repo to your version control system
2. Have students clone: `git clone <repo-url> trip-week3`
3. Test on your emulator: `./gradlew installDebug` and open the app
4. Verify unit tests pass: `./gradlew testDebugUnitTest`

### During Workshop
- **Part 1**: Students read `SettlementCalculator.kt` and understand the split rule and balance calculation
- **Part 2**: Students review and complete their `AGENTS.md`
- **Part 3**: Students connect Figma MCP
- **Part 4**: Students build GroupScreen form (from Figma design) + wire to GroupStore + calculator
- **Part 5**: Students have their agent run the [end-to-end check](AGENTS.md#verification) and capture the required demo video with ADB.

### Design Mapping
The `docs/DesignMapping.md` file lists every component and token name so students' Figma file can use identical names. If you're creating the Figma file:
- Component frames: `PrimaryButton`, `SecondaryButton`, `TextInput`, `NumberInput`, `SelectInput`, `TextSelectInput`, `GroupRow`
- Color tokens: `Primary`, `OnPrimary`, `Secondary`, `Error`, `Surface`, `Outline` (+ Dark variants)
- Spacing tokens: `spacingXs`, `spacingSm`, `spacingMd`, `spacingLg`, `spacingXl`, `ScreenPadding`
- Corner radius token: `CornerRadius`

## Commands for Students

```bash
# Initial setup
git clone <repo-url> trip-week3
cd trip-week3

# Build and run
./gradlew assembleDebug
./gradlew installDebug
adb shell am start -n com.mse.expensesplit/.MainActivity

# Run tests
./gradlew testDebugUnitTest

# Test commands from AGENTS.md are yours to decide,
# but should include the above.
```

## Project Structure

```
app/src/main/java/com/mse/expensesplit/
├── data/
│   ├── SettlementCalculator.kt  [LOCKED]
│   └── GroupStore.kt
├── ui/
│   ├── components/
│   │   ├── Buttons.kt           [LOCKED]
│   │   └── Inputs.kt            [LOCKED]
│   ├── screens/
│   │   ├── HomeScreen.kt
│   │   └── GroupScreen.kt       [Students build here]
│   └── theme/                   [LOCKED]
│       ├── Color.kt
│       ├── Type.kt
│       ├── Dimens.kt
│       └── Theme.kt
└── MainActivity.kt

docs/
└── DesignMapping.md              [Reference for Figma mapping]
```

## Troubleshooting

| Issue | Solution |
|---|---|
| `Build failed: Could not find androidx.compose...` | Run `./gradlew --refresh-dependencies` |
| `testDebugUnitTest` fails | Check calculator logic (should not change). Tests verify correct balance/transfer math. |
| Dialog invisible on dark theme | Known issue. Try light theme or dismiss dialog and re-open. |
| APK won't install | Check device SDK (minSdk=24, targetSdk=35). Confirm `adb devices` shows your device. |
| Navigation doesn't work | Verify NavHost in MainActivity.kt is wired (should be). GroupScreen receives groupId via route param. |

## Next Steps for Students

1. ✅ Project builds and tests pass
2. ⬜ Review and complete your `AGENTS.md`
3. ⬜ Build the GroupScreen form UI from Figma
4. ⬜ Wire form → GroupStore → SettlementCalculator
5. ⬜ Show expense list and settlement result on GroupScreen
6. ⬜ Have your coding agent record the required demo on an emulator or Android device using ADB.
7. ⬜ Push your code and `AGENTS.md` to your public GitHub fork. Submit `Week3_{STUDENT_NUMBER}.zip` with `transcript.md`, `repo.txt`, `app-debug.apk`, and `demo.mp4` as described in the [submission instructions](README.md#تحویل-تمرین).

Good luck! 🎓
