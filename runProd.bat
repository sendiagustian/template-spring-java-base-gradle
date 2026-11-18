@echo off
rem Runs the prod profile in this terminal (continuous compile + bootRun). See run.ps1.
powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0run.ps1" prod %*
