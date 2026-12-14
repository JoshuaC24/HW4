package edu.monmouth.hw3;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.PrintStream;
import java.util.HashMap;
import java.util.Properties;
import java.util.regex.Pattern;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.NoSuchElementException;

import edu.monmouth.owner.Owner;
import edu.monmouth.owner.OwnerException;

import edu.monmouth.vehicle.Vehicle;
import edu.monmouth.vehicle.Car;
import edu.monmouth.vehicle.Boat;
import edu.monmouth.vehicle.Airplane;
import edu.monmouth.vehicle.CarException;
import edu.monmouth.vehicle.BoatException;
import edu.monmouth.vehicle.PowerTypes;

public class HW3 {

    public static void main(String[] args) {

        Properties properties = initialize(args);

        String keyValueDelimiter = getProperty(properties, HW3Constants.KEYVALUEDELIMITER);

        String dataDelimiter = getProperty(properties, HW3Constants.DATADELIMITER);

        testVehicles();

        HashMap<Owner, Vehicle> owners =new HashMap<Owner, Vehicle>();

        readData(args[HW3Constants.DATAARG],owners,keyValueDelimiter,dataDelimiter);

        System.out.println("\nNumber of mappings: "+ owners.size());

        System.out.println("\nEntire HashMap:");

        printMap(owners);

        testHashMap(owners);

        System.out.println("Assignment 3 - Part 2:");

        Deque<Owner> stack = new ArrayDeque<Owner>();

        for (Owner owner : owners.keySet()) {
            stack.push(owner);
        }

        try {
            while (true) {
                System.out.println(stack.pop());
            }
        } catch (NoSuchElementException e) {
            System.out.println("All owners have been popped off the stack.");
        }
    }

    private static Properties initialize(String[] args) {

        if (args.length != HW3Constants.REQUIREDARGS) {

            System.err.println("Usage: HW3 <properties file> <data file>");

            System.exit(HW3Constants.BADARGS);
        }

        Properties properties = new Properties();

        try (FileReader reader =new FileReader(args[HW3Constants.PROPERTYARG])) {

            properties.load(reader);

        } catch (IOException | IllegalArgumentException e) {

            System.err.println("Cannot read properties file: " + e.getMessage());

            System.exit(HW3Constants.BADFILE);
        }

        properties.list(System.out);

        String logFile = getProperty(properties, HW3Constants.LOGFILE);

        try {

            PrintStream redirectStream =
                new PrintStream(logFile);

            System.setOut(redirectStream);
            System.setErr(redirectStream);

        } catch (FileNotFoundException e) {

            System.err.println( "Cannot redirect output: " + e.getMessage() );

            System.exit(HW3Constants.BADREDIRECT);
        }

        return properties;
    }

    
    
    private static String getProperty(
            Properties properties, String key) {

        String value = properties.getProperty(key);

        if (value == null || value.isEmpty()) {

            System.err.println("Missing property: " + key);

            System.exit(HW3Constants.BADPROPERTY);
        }

        return value;
    }

    
    
    private static void testVehicles() {

        System.out.println("Testing equals() and hashCode()");

        try {

            Vehicle car1 = new Car(PowerTypes.GASOLINE, 4);
            Vehicle car2 = new Car(PowerTypes.GASOLINE, 4);
            Vehicle car3 = new Car(PowerTypes.ELECTRICITY, 10);

            System.out.println("\nTesting Cars:");

            compareVehicles(car1, car2);
            compareVehicles(car1, car3);

            Vehicle boat1 = new Boat(PowerTypes.FUELOIL, 100);
            Vehicle boat2 = new Boat(PowerTypes.FUELOIL, 100);
            Vehicle boat3 = new Boat(PowerTypes.GASOLINE, 50);

            System.out.println("\nTesting Boats:");

            compareVehicles(boat1, boat2);
            compareVehicles(boat1, boat3);

            Vehicle airplane1 =new Airplane(PowerTypes.GASOLINE);

            Vehicle airplane2 = new Airplane(PowerTypes.GASOLINE);

            Vehicle airplane3 =new Airplane(PowerTypes.ELECTRICITY);

            System.out.println("\nTesting Airplanes:");

            compareVehicles(airplane1, airplane2);
            compareVehicles(airplane1, airplane3);

        } catch (CarException | BoatException e) {

            System.err.println(e.getMessage());
        }
    }

    private static void compareVehicles(
            Vehicle vehicle1, Vehicle vehicle2) {

        System.out.println("\nVehicle 1: " + vehicle1);
        System.out.println("Vehicle 2: " + vehicle2);

        System.out.println("equals(): "+ vehicle1.equals(vehicle2));

        System.out.println("Vehicle 1 hashCode(): "+ vehicle1.hashCode());

        System.out.println("Vehicle 2 hashCode(): "+ vehicle2.hashCode());

        System.out.println("Same hashCode(): "+ (vehicle1.hashCode() == vehicle2.hashCode()));
    }

    private static void readData(
            String fileName,
            HashMap<Owner, Vehicle> owners,
            String keyValueDelimiter,
            String dataDelimiter) {

        try (BufferedReader reader =
                new BufferedReader(new FileReader(fileName))) {

            String line;
            int lineNumber = 0;

            while ((line = reader.readLine()) != null) {

                lineNumber++;

                try {

                    String[] parts = line.split(Pattern.quote(keyValueDelimiter), -1);

                    if (parts.length !=HW3Constants.KEYVALUEFIELDS) {

                        throw new IllegalArgumentException("Invalid owner and vehicle format.");
                    }

                    Owner owner = createOwner(parts[0], dataDelimiter);

                    Vehicle vehicle = createVehicle( parts[1], dataDelimiter);

                    owners.put(owner, vehicle);

                } catch (OwnerException |
                         CarException |
                         BoatException |
                         IllegalArgumentException e) {

                    System.err.println("Invalid line " + lineNumber + " [" + line + "] discarded: " + e.getMessage());
                }
            }

        } catch (IOException e) {

            System.err.println("Cannot read data file: " + e.getMessage());

            System.exit(HW3Constants.BADFILE);
        }
    }

    private static Owner createOwner(
            String data, String delimiter)
            throws OwnerException {

        String[] fields = data.split(
            Pattern.quote(delimiter), -1
        );

        if (fields.length != HW3Constants.OWNERFIELDS) {

            throw new IllegalArgumentException("Expected 2 owner fields.");
        }

        String name = fields[0];

        int yearOfBirth = Integer.parseInt(fields[1]);

        return new Owner(name, yearOfBirth);
    }

    private static Vehicle createVehicle(
            String data, String delimiter)
            throws CarException, BoatException {

        String[] fields = data.split(
            Pattern.quote(delimiter), -1
        );

        if (fields.length != HW3Constants.VEHICLEFIELDS) {

            throw new IllegalArgumentException("Expected 3 vehicle fields." );
        }

        String type = fields[0];

        PowerTypes power = PowerTypes.valueOf(fields[1]);

        int size = Integer.parseInt(fields[2]);

        if (type.equals(HW3Constants.CARCODE)) {

            return new Car(power, size);

        } else if (type.equals(HW3Constants.BOATCODE)) {

            return new Boat(power, size);
        }

        throw new IllegalArgumentException("Unknown vehicle type: " + type);
    }

    
    
    private static void printMap(
            HashMap<Owner, Vehicle> owners) {

        for (Owner owner : owners.keySet()) {

            System.out.println(owner + " -> " + owners.get(owner));
        }
    }

    
    
    private static void testHashMap(
            HashMap<Owner, Vehicle> owners) {

        try {

            Owner inMap = new Owner("Alan Turing", 1912);

            System.out.println("\nTesting existing owner:");
            System.out.println(inMap);

            System.out.println("containsKey(): " + owners.containsKey(inMap));

            System.out.println("remove(): "+ owners.remove(inMap));

            System.out.println("\nHashMap after removal:");

            printMap(owners);

            System.out.println("Number of mappings: "+ owners.size());

            Owner notInMap = new Owner("John Smith", 2000);

            System.out.println("\nTesting nonexistent owner:");
            System.out.println(notInMap);

            System.out.println("containsKey(): "+ owners.containsKey(notInMap));

            System.out.println("remove(): "+ owners.remove(notInMap));

        } catch (OwnerException e) {

            System.err.println(e.getMessage());
        }
    }
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
}