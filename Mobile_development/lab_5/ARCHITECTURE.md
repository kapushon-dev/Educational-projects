# Password Manager data flow

| Screen | Data displayed | User actions | Business rule | ViewModel | UseCase | Repository operation |
| --- | --- | --- | --- | --- | --- | --- |
| Password list | Service, login, category, marked state | Search, open details, open settings, add a record | Case-insensitive search over service, login, and category | `PasswordListViewModel` | `ObservePasswordsUseCase` | `observePasswords()` |
| Password details | Service, login, masked password, website, category, notes, marked state | Toggle marked state, go back | Persist the marked state in the shared password source | `PasswordDetailsViewModel` | `ObservePasswordUseCase`, `SetPasswordMarkedUseCase` | `observePassword(id)`, `setMarked(id, marked)` |
| Add password | Service, login, password, website, category, notes | Validate, save, cancel | Trim text fields; require a 2–50 character service name, a login, and a password | `AddPasswordViewModel` | `AddPasswordUseCase` | `addPassword(password)` |

Login and settings are static destinations and do not read or modify application data, so they remain outside this data flow until they gain data-backed behavior. Unimplemented profile and heir-data placeholders and their empty navigation destinations have been removed.
