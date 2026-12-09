# Appium Automation Framework

Java / TestNG / Page Object Model framework for the Sauce Labs **My Demo App** (Android), using Appium 2 and UiAutomator2.

## Technologies

- Java 17
- Maven
- TestNG
- Appium Java Client 9
- UiAutomator2

## Project layout

- `src/test/java/base` — `BaseTest`, `BasePage`
- `src/test/java/pages` — screen Page Objects (`@AndroidFindBy`)
- `src/test/java/components` — shared UI sections (header, order items)
- `src/test/java/tests` — nine permanent scenarios
- `src/test/resources` — capabilities and test data

## Prerequisites

1. JDK 17+ and Maven
2. Appium 2 with the UiAutomator2 driver
3. A real Android device or emulator with USB debugging enabled
4. My Demo App APK from the [Releases page](https://github.com/saucelabs/my-demo-app-android/releases)

## Setup

1. Clone this repository.
2. Download the APK and save it as:

   ```text
   apps/my-demo-app.apk
   ```

   The `apps/` folder and `*.apk` files are gitignored. Install the app on the device once; the framework uses `no.reset=true` and does not reinstall between tests.

3. Start Appium:

   ```bash
   appium --address 127.0.0.1 --port 4723
   ```

4. Confirm the device is connected:

   ```bash
   adb devices -l
   ```

5. Edit `src/test/resources/config.properties` for your machine:

   | Property | Purpose |
   |---|---|
   | `device.name` | Friendly device/model name |
   | `device.udid` | Device serial from `adb devices` |
   | `app.path` | Path to the APK (default: `apps/my-demo-app.apk`) |
   | `appium.server.url` | Appium server URL |

   Leave `no.reset=true` and `full.reset=false` unless you intentionally change reset behavior.

### Demo login data

Credentials in `login-test-data.properties` are the **public My Demo App demo accounts**, not personal secrets.

## Run tests

Compile:

```bash
mvn clean test-compile
```

Run the full suite (nine scenarios):

```bash
mvn clean test
```

Run one class:

```bash
mvn test -Dtest=LoginTest
```

Failed tests store screenshots under `target/screenshots/` (gitignored).

## Test scenarios

1. Valid login  
2. Locked-account login  
3. Empty-field login validation (three cases)  
4. Scroll to an initially off-screen product and open it  
5. Add a product to the cart and verify contents/total  
6. Full checkout flow  
7. Background / foreground with cart persistence  
