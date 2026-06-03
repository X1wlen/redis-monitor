@echo off
cd /d %~dp0backend
echo Starting Easy Monitor backend...
mvn spring-boot:run
