NetBeans: File > Open Project > choose this folder (Maven project), then Run (F6). Data is saved automatically to data.ser; the log goes to log.txt.
Command line (JDK 11+), from this folder:
  Windows:  javac -d out -sourcepath src\main\java src\main\java\studentmanagement\Main.java
            java -cp out studentmanagement.Main
  Mac/Linux: javac -d out -sourcepath src/main/java src/main/java/studentmanagement/Main.java
             java -cp out studentmanagement.Main

Design patterns used:
  Singleton : Logger, CourseRegistrationSystem, GradeProcessingSystem        (singletons/)
  Factory   : StudentFactory, CourseFactory                                  (factories/)
  Observer  : Subject, EventObserver, LogObserver, UiObserver                (observers/)
  Prototype : Course.copy() + "Duplicate Selected" button in the Courses tab (models/Course.java, SchoolFacade.duplicateCourse)
  Proxy     : SchoolFacadeProxy (lazy creation + logging) in front of SchoolFacade (proxy/)
  (Extra)   : Strategy (strategies/) and Facade (facade/)
