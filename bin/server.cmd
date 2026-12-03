@chcp 65001 >nul
@start "Server" java -ea -esa -Dfile.encoding=UTF-8 -cp ".;lib\*" csdev.server.ServerMain
