## Description of dist Folder
Contain your executable jars in the format `gxx-iteration-i.jar`. To export a
jar file in IntelliJ, you must first define an artifact and then compile it.
To define the jar artifact:
1. File → Project Structure...
2. Artifact → Click "+" → JAR → From module with dependencies...
3. Specify the main class (e.g., ulb.infof307.gxx.controllers.MainController) and then click on OK
4. You can then change the name of the jar (Name fields), the output directory
   (fields Output directory),...
5. Click on OK
   To compile the jar :
1. Build → Build Artifacts...
2. Select the artifact you just created and click Build.

---
TO ADD : CHANGE LOG