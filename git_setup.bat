@echo off
setlocal
chcp 65001 > nul

echo ============================================
echo  AI Resume Screener - Git Setup + Push
echo ============================================
echo.

cd /d "D:\ai-resume-screener"
if %ERRORLEVEL% neq 0 ( echo ERROR: Could not cd to D:\ai-resume-screener & pause & exit /b 1 )

REM Remove any broken .git directory (clear attributes first to avoid locked-file issues)
if exist ".git" (
    echo Clearing attributes on .git ...
    attrib -r -h -s ".git\*.*" /s /d 2>nul
    echo Removing existing .git directory...
    rmdir /s /q ".git" 2>nul
    if exist ".git" (
        echo WARNING: Could not fully remove .git - retrying after 2 seconds...
        timeout /t 2 /nobreak > nul
        rmdir /s /q ".git" 2>nul
    )
)

echo Initialising git repository...
git init -b main
if %ERRORLEVEL% neq 0 ( echo ERROR: git init failed & pause & exit /b 1 )

echo.
echo Setting local git identity...
git config user.email "prabhjotsingh5424@gmail.com"
git config user.name "yashpratap-dev"

echo.
echo Staging all files...
git add .
if %ERRORLEVEL% neq 0 ( echo ERROR: git add failed & pause & exit /b 1 )

echo.
echo Files staged. Showing status:
git status --short

echo.
echo Creating initial commit...
git commit -m "Initial commit: AI Resume Screener API - Spring Boot + Groq AI Integration"
if %ERRORLEVEL% neq 0 ( echo ERROR: git commit failed & pause & exit /b 1 )

echo.
echo Adding remote origin...
git remote add origin https://github.com/yashpratap-dev/ai-resume-screener.git
if %ERRORLEVEL% neq 0 ( echo ERROR: git remote add failed & pause & exit /b 1 )

echo.
echo Pushing to GitHub...
echo (If prompted for credentials, use your GitHub username and a Personal Access Token as the password)
echo.
git push -u origin main
if %ERRORLEVEL% neq 0 (
    echo.
    echo ============================================
    echo  PUSH FAILED - Authentication Required
    echo ============================================
    echo.
    echo Your commit is saved locally. To push, you need a GitHub PAT:
    echo.
    echo  1. Go to: https://github.com/settings/tokens/new
    echo  2. Note: "ai-resume-screener push"
    echo  3. Expiration: 7 days
    echo  4. Scope: check "repo"
    echo  5. Click "Generate token" and COPY it
    echo.
    echo  Then run this command (replace TOKEN with your actual token):
    echo.
    echo     git -C "D:\ai-resume-screener" push https://TOKEN@github.com/yashpratap-dev/ai-resume-screener.git main
    echo.
    echo ============================================
    pause
    exit /b 1
)

echo.
echo ============================================
echo  SUCCESS! Project pushed to GitHub.
echo  https://github.com/yashpratap-dev/ai-resume-screener
echo ============================================
pause
endlocal
