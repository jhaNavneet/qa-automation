# QA Automation Practice (Selenium + TestNG + RestAssured + Maven)

Small automation project that tests the **Student Manager** app (the `fullstack-qa-practice` project):
- **API tests** (RestAssured) - login, CRUD, validation, 401 / 404 / 409 / 400
- **UI tests** (Selenium + Page Object Model) - login, add / delete student, validation error, search, logout
- Reports through Maven Surefire, ready for **Jenkins**

## Folder structure
```
qa-automation-practice/
  pom.xml                      dependencies + Surefire config
  testng.xml                   which test classes run
  Jenkinsfile                  optional, for a Pipeline job later
  src/test/java/
    utils/   Config, ApiHelper     settings + shared API helpers
    pages/   LoginPage, DashboardPage   Page Objects (UI locators + actions)
    api/     StudentApiTest        API tests
    ui/      BaseUiTest, LoginUiTest, StudentUiTest   UI tests
```

## What you need installed
1. **Java 17** (JDK)  -  check: `java -version`
2. **Maven** - download the "Binary zip" from https://maven.apache.org/download.cgi, unzip to `C:\apache-maven-3.9.9`
   (use your real folder name below). Add `C:\apache-maven-3.9.9\bin` to the PATH, then check: `mvn -version`
3. **Google Chrome** (Selenium downloads the matching driver automatically; internet needed the first time)
4. **Git** - https://git-scm.com/downloads

## Run locally
1. Start the Student Manager app in a command prompt and leave it open:
   ```
   cd /d D:\fullstack-qa-practice
   python server.py
   ```
2. In another command prompt, in this project folder:
   ```
   mvn clean test                    # all tests (UI runs headless = no visible browser)
   mvn clean test -Dgroups=api       # API tests only
   mvn clean test -Dgroups=ui        # UI tests only
   mvn clean test -Dheadless=false   # watch Chrome do the UI tests
   mvn clean test -DbaseUrl=http://127.0.0.1:5000
   ```
3. Results: console output, `target/surefire-reports/`, and screenshots of failed UI tests in `target/screenshots/`.

## Put it on Git (GitHub)
1. Create an empty repository on github.com (name: `qa-automation-practice`). For practice, choose **Public**
   so Jenkins needs no credentials.
2. In this project folder:
   ```
   git init
   git add .
   git commit -m "First commit: QA automation practice project"
   git branch -M main
   git remote add origin https://github.com/YOUR-USERNAME/qa-automation-practice.git
   git push -u origin main
   ```
   (First push opens a GitHub login window. If asked for a password, use a Personal Access Token.)

## Run it in Jenkins (Freestyle job)
1. Jenkins -> **New Item** -> name `qa-automation-practice` -> **Freestyle project** -> OK.
2. **Source Code Management** -> **Git** -> Repository URL = your GitHub URL, Branch = `*/main`.
3. **Build Steps** -> **Add build step** -> **Execute Windows batch command**:
   ```
   set JAVA_HOME=C:\Program Files\Java\jdk-17
   "C:\apache-maven-3.9.9\bin\mvn.cmd" clean test
   ```
   (Change both paths to match your computer.)
4. **Post-build Actions** -> **Publish JUnit test result report** -> Test report XMLs: `target/surefire-reports/*.xml`
5. Optional: **Archive the artifacts** -> `target/screenshots/*.png`
6. **Save**. Make sure `python server.py` is running on the same PC, then click **Build Now**.
7. Open the build -> **Test Result** to see passed / failed tests, and **Console Output** for details.

Jenkins runs without a screen, so the UI tests must stay **headless** (the default).

## Troubleshooting
| Problem | Fix |
|---|---|
| `Connection refused` in tests | Start the app: `python server.py` |
| `mvn` is not recognized | Add Maven's `bin` folder to PATH, or use the full path to `mvn.cmd` |
| `git` not found in Jenkins | Install Git, then restart the Jenkins service (Services -> Jenkins -> Restart) |
| `release version 17 not supported` | Maven is using an older Java - set `JAVA_HOME` to the JDK 17 folder |
| Chrome / driver errors in Jenkins | Make sure Chrome is installed for all users; the PC needs internet access |
| UI tests fail only in Jenkins | Open the screenshots in `target/screenshots` |

## Practice ideas
- Add a test for filtering by status and course (API and UI)
- Add `EditStudentTest`: edit a student in the UI, verify with the API
- Add a test that a logged-out token is rejected (`POST /api/logout`, then `GET /api/students` -> 401)
- Read the password and base URL from a config file instead of `Config.java`
- Add retry for flaky tests (TestNG `IRetryAnalyzer`)
- Schedule the job in Jenkins (Build Triggers -> Build periodically)
