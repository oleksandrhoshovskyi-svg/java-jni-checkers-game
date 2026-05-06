# Java JNI Checkers Game

Java Swing checkers game using JNI to connect the Java interface with native C++ game logic.

The project is split into two parts: a Java/Swing application and a native C++ library. The Java part handles the graphical interface and user interaction, while the C++ part contains the native logic accessed through JNI.

## Main Features

- Checkers game implemented with Java and C++
- Java Swing graphical interface
- JNI integration between Java and native C++ code
- Separate Java and native project structure
- Board rendering and user interaction
- Native methods declared in Java and implemented in C++
- Unit test file for checking game behavior
- CMake-based setup for the native library

## Technologies Used

- Java
- Java Swing
- JNI
- C++
- CMake
- IntelliJ IDEA
- CLion
- Git / GitHub

## Project Structure

```text
java-jni-checkers-game/
├── java/
│   └── src/
│       ├── main/
│       │   └── Main.java
│       └── test/
│           └── MainTest.java
├── native/
│   ├── CMakeLists.txt
│   ├── library.cpp
│   ├── library.h
│   ├── main_Main.cpp
│   └── main_Main.h
├── .gitignore
└── README.md
```

## How It Works

The Java part starts the application window and handles the visual interface of the game.

The native C++ part is connected through JNI. Java declares native methods, and the corresponding C++ functions implement the logic behind those methods.

The JNI bridge files connect both sides of the project:

```text
Main.java
main_Main.h
main_Main.cpp
```

## Java Part

The Java source code is located in:

```text
java/src/main/
```

It contains the main application class and the Swing-based game interface.

The test file is located in:

```text
java/src/test/
```

## Native C++ Part

The native source code is located in:

```text
native/
```

It contains the C++ implementation and the CMake configuration for building the native library.

## Build Notes

This project uses two development environments:

- IntelliJ IDEA for the Java part
- CLion for the C++ / JNI native part

The native library should be built from the `native/` folder using CMake.  
The Java application then loads the compiled native library through JNI.

## Notes

This project was created as a Java/C++ JNI practice project.

The main goal is to demonstrate how a Java desktop application can use native C++ code through JNI, while keeping the Java interface and native logic in separate parts of the same project.
