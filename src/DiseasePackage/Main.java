package DiseasePackage;

public class Main {
    public static void main(String[] args) {
        if (args[0] == null) {
            System.out.println("Please input a file name");
            return;
        }

        String file = args[0];
        Parser parser = new Parser();
        parser.readConfigFile(file);
    }
}
