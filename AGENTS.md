# ExpenseSplit
- Build: .\gradlew.bat :app:assembleDebug
- Test: .\gradlew.bat :app:testDebugUnitTest
- GroupScreen.kt handles the form and receipt. GroupStore.kt stores groups.
- Locked: SettlementCalculator.kt, ui/components/, ui/theme/.
- Never delete, skip, or weaken tests. Change tests only when explicitly requested. After a production change run unit tests and record actual output.
- Verify missing inputs do not add expenses and Taxi 90000 paid by Sara, shared by Sara/Ali/Nima, yields Ali and Nima owing Sara 30000 each.
