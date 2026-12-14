package edu.monmouth.hw4;

import java.util.Comparator;
import edu.monmouth.vehicle.Airplane;

public class AirplanePowerSource implements Comparator<Airplane> {

    @Override
    public int compare(Airplane airplane1, Airplane airplane2) {

        return airplane2.getPowerSource().compareTo(
               airplane1.getPowerSource());
    }





}