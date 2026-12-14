package edu.monmouth.hw4;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.PrintStream;
import java.util.Properties;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Pattern;

import edu.monmouth.vehicle.*;

public class HW4 {

    public static void main(String[] args) {

        Properties properties = initialize(args);

        testVehicles();

        String dataFile = getProperty(properties, HW4Constants.DATAFILE);

        String delimiter = getProperty(properties, HW4Constants.DELIMITER);

        Set<Car> cars = new TreeSet<Car>();
        Set<Boat> boats = new TreeSet<Boat>();
        Set<Airplane> airplanes = new TreeSet<Airplane>();

        readData(dataFile, delimiter, cars, boats, airplanes);

        printSet("Cars ascending", cars);
        printSet("Boats ascending", boats);
        printSet("Airplanes ascending", airplanes);

        Set<Car> treeCarEngineSize =
                new TreeSet<Car>(new CarEngineSize());

        treeCarEngineSize.addAll(cars);

        printSet("Cars descending by engine size", treeCarEngineSize);

        Set<Boat> treeBoatLength =
                new TreeSet<Boat>(new BoatLength());

        treeBoatLength.addAll(boats);

        printSet("Boats descending by length", treeBoatLength);

        Set<Airplane> treeAirplanePower =
                new TreeSet<Airplane>(new AirplanePowerSource());

        treeAirplanePower.addAll(airplanes);

        printSet("Airplanes descending by power source", treeAirplanePower);
    }



    
    
    private static Properties initialize(String[] args) {

        if (args.length != HW4Constants.REQUIREDARGS) {

            System.err.println("Usage: HW4 <properties file>");

            System.exit(HW4Constants.BADARGS);
        }

        Properties properties = new Properties();

        try (FileReader reader =
                new FileReader(args[HW4Constants.PROPERTYARG])) {

            properties.load(reader);

        } catch (IOException | IllegalArgumentException e) {

            System.err.println("Cannot read properties file: " + e.getMessage());

            System.exit(HW4Constants.BADFILE);
        }

        properties.list(System.out);

        String logFile = getProperty(properties, HW4Constants.LOGFILE);

        String stage = properties.getProperty(HW4Constants.STAGE);

        if (!HW4Constants.DEVELOPMENT.equals(stage)) {

            try {

                PrintStream redirectStream = new PrintStream(logFile);

                System.setOut(redirectStream);
                System.setErr(redirectStream);

            } catch (FileNotFoundException e) {

                System.err.println("Cannot redirect output: " + e.getMessage());

                System.exit(HW4Constants.BADREDIRECT);
            }
        }

        return properties;
    }



    
    
    private static String getProperty(Properties properties, String key) {

        String value = properties.getProperty(key);

        if (value == null || value.isEmpty()) {

            System.err.println("Missing property: " + key);

            System.exit(HW4Constants.BADPROPERTY);
        }

        return value;
    }


    
    

    private static void testVehicles() {

        try {

            System.out.println("Testing Cars:");

            Car car1 = new Car(PowerTypes.GASOLINE, 4);
            Car car2 = new Car(PowerTypes.GASOLINE, 4);
            Car car3 = new Car(PowerTypes.FUELOIL, 4);
            Car car4 = new Car(PowerTypes.GASOLINE, 5);

            testPair(car1, car2, car1.compareTo(car2));
            testPair(car1, car3, car1.compareTo(car3));
            testPair(car1, car4, car1.compareTo(car4));


            System.out.println("\nTesting Boats:");

            Boat boat1 = new Boat(PowerTypes.GASOLINE, 100);
            Boat boat2 = new Boat(PowerTypes.GASOLINE, 100);
            Boat boat3 = new Boat(PowerTypes.FUELOIL, 100);
            Boat boat4 = new Boat(PowerTypes.GASOLINE, 110);

            testPair(boat1, boat2, boat1.compareTo(boat2));
            testPair(boat1, boat3, boat1.compareTo(boat3));
            testPair(boat1, boat4, boat1.compareTo(boat4));


            System.out.println("\nTesting Airplanes:");

            Airplane airplane1 = new Airplane(PowerTypes.GASOLINE);
            Airplane airplane2 = new Airplane(PowerTypes.GASOLINE);
            Airplane airplane3 = new Airplane(PowerTypes.ELECTRICITY);

            testPair(airplane1, airplane2, airplane1.compareTo(airplane2));
            testPair(airplane1, airplane3, airplane1.compareTo(airplane3));

        } catch (CarException | BoatException e) {

            System.err.println(e.getMessage());
        }
    }


    
    

    private static void testPair(
            Vehicle first, Vehicle second, int comparison) {

        System.out.println("\nVehicle 1: " + first);

        System.out.println("Vehicle 2: " + second);

        System.out.println("equals(): " + first.equals(second));

        System.out.println("compareTo(): " + comparison);

        System.out.println("Vehicle 1 hashCode(): " + first.hashCode());

        System.out.println("Vehicle 2 hashCode(): " + second.hashCode());

        System.out.println("Consistent: " +((first.equals(second) == (comparison == 0))&& (!first.equals(second) || first.hashCode() == second.hashCode())));
    }


    
    

    private static void readData(
            String fileName,
            String delimiter,
            Set<Car> cars,
            Set<Boat> boats,
            Set<Airplane> airplanes) {

        try (BufferedReader reader =
                new BufferedReader(new FileReader(fileName))) {

            String line;
            int lineNumber = 0;

            while ((line = reader.readLine()) != null) {

                lineNumber++;

                if (line.trim().isEmpty() || line.trim().startsWith("#")) {

                    continue;
                }

                try {

                    String[] fields =
                            line.split(Pattern.quote(delimiter), -1);

                    if (fields[0].equals(HW4Constants.AIRPLANECODE)) {

                        if (fields.length != HW4Constants.AIRPLANEFIELDS) {

                            throw new IllegalArgumentException("Expected 2 airplane fields.");
                        }

                        PowerTypes power =PowerTypes.valueOf(fields[1].trim());

                        airplanes.add(new Airplane(power));

                    } else {

                        if (fields.length != HW4Constants.VEHICLEFIELDS) {

                            throw new IllegalArgumentException("Expected 3 vehicle fields.");
                        }

                        PowerTypes power =PowerTypes.valueOf(fields[1].trim());

                        int size = Integer.parseInt(fields[2].trim());

                        if (fields[0].equals(HW4Constants.CARCODE)) {

                            cars.add(new Car(power, size));

                        } else if (fields[0].equals(HW4Constants.BOATCODE)) {

                            boats.add(new Boat(power, size));

                        } else {

                            throw new IllegalArgumentException("Unknown vehicle type: " + fields[0]);
                        }
                    }

                } catch (CarException | BoatException |
                         IllegalArgumentException e) {

                    System.err.println("Invalid line " + lineNumber +" [" + line + "] discarded: " + e.getMessage());
                }
            }

        } catch (IOException e) {

            System.err.println("Cannot read data file: " + e.getMessage());

            System.exit(HW4Constants.BADFILE);
        }
    }



    private static void printSet(
            String title, Set<? extends Vehicle> vehicles) {

        System.out.println("\n" + title + ":");

        for (Vehicle vehicle : vehicles) {

            System.out.println(vehicle);
        }

        System.out.println("Number of vehicles: " + vehicles.size());
    }










}