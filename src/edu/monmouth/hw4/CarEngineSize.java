package edu.monmouth.hw4;

import java.util.Comparator;
import edu.monmouth.vehicle.Car;

public class CarEngineSize implements Comparator<Car> {

    @Override
    public int compare(Car car1, Car car2) {

        return Integer.compare(car2.getEngineSize(),
                               car1.getEngineSize());
    }
    
    
    
    
    
    
    
}