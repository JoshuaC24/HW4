package edu.monmouth.hw4;

import java.util.Comparator;
import edu.monmouth.vehicle.Boat;

public class BoatLength implements Comparator<Boat> {

    @Override
    public int compare(Boat boat1, Boat boat2) {

        return Integer.compare(boat2.getLength(),
                               boat1.getLength());
    }






}