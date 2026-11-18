@echo off
rem Runs the local profile in this terminal (continuous compile + bootRun). See run.ps1.
powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0run.ps1" local %*
