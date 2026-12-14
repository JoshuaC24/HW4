package edu.monmouth.vehicle;

public class Airplane implements Vehicle, Comparable<Airplane> {
	
    private PowerTypes powerSource;

    public Airplane(PowerTypes powerSource) {
        setPowerSource(powerSource);
    }

    public PowerTypes getPowerSource() {
        return powerSource;
    }

    public void setPowerSource(PowerTypes powerSource) {
        this.powerSource = powerSource;
    }

    @Override
    public void go() {
        System.out.println("The airplane is flying");
    }

    @Override
    public void stop() {
        System.out.println("The airplane is grounded");
    }

    @Override
    public PowerTypes powerBy() {
        return getPowerSource();
    }

    @Override
    public String toString() {
        return "Airplane power source: " + powerSource;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        Airplane other = (Airplane) obj;
        return powerSource == other.powerSource;
    }

   
    @Override
    public int hashCode() {
        int hash = 31;

        hash = 31 * hash + (powerSource == null ? 0 : powerSource.ordinal());

        return hash;
    }

    
    @Override
    public int compareTo(Airplane other) {
        System.out.println("Airplane compareTo() invoked");

        return powerSource.compareTo(other.powerSource);
    }
    
    
    
    
    
}