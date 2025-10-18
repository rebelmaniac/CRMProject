#!/bin/bash
# Compile script for CRM application with MySQL support

cd src

javac -cp ".:/Users/rebelmaniac/Documents/Repos/Ivytech/SDEV 200/mysql-connector-j-9.4.0.jar" \
  --module-path ~/Desktop/javafx-sdk-21/lib \
  --add-modules javafx.controls,javafx.fxml \
  DatabaseManager.java Person.java Client.java BusinessOwner.java \
  Project.java Note.java Task.java Invoice.java CRMManager.java \
  InvoiceCalendar.java Main.java

if [ $? -eq 0 ]; then
    echo "✅ Compilation successful!"
else
    echo "❌ Compilation failed!"
    exit 1
fi
