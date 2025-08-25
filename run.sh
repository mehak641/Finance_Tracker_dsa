#!/bin/bash

echo "Cleaning old class files..."
rm -f *.class

echo "Compiling Java file..."
javac FinanceTracker.java

if [ $? -ne 0 ]; then
    echo "Compilation failed. Please check for errors."
    exit 1
fi

echo "Compilation successful."
echo
echo "Running Personal Finance Tracker..."
java FinanceTracker