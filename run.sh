#!/bin/bash
# Run script for CRM application with MySQL support

cd src

java -cp ".:/Users/rebelmaniac/Documents/Repos/Ivytech/SDEV 200/mysql-connector-j-9.4.0.jar" \
  --module-path ~/Desktop/javafx-sdk-21/lib \
  --add-modules javafx.controls,javafx.fxml \
  Main
