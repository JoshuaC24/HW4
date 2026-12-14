
package edu.monmouth.owner;

public class Owner {

    private String name;
    private int yearOfBirth;

    public Owner(String name, int yearOfBirth)
            throws OwnerException {

        setName(name);
        setYearOfBirth(yearOfBirth);
    }

    
    
    public void setName(String name) throws OwnerException {

        if (name == null || name.trim().isEmpty()) {
            throw new OwnerException("Invalid owner name.");
        }

        this.name = name;
    }

    public String getName() {
        return name;
    }

    public void setYearOfBirth(int yearOfBirth)
            throws OwnerException {

        if (yearOfBirth < 1000) {
            throw new OwnerException(
                "Year of birth must be at least 1000."
            );
        }

        this.yearOfBirth = yearOfBirth;
    }

    public int getYearOfBirth() {
        return yearOfBirth;
    }

    
    
    @Override
    public boolean equals(Object obj) {

        if (this == obj) {
            return true;
        }

        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }

        Owner other = (Owner) obj;

        return name.equals(other.name)
            && yearOfBirth == other.yearOfBirth;
    }

    
    
    @Override
    public int hashCode() {

        int hash = 31;

        hash = 31 * hash + name.hashCode();
        hash = 31 * hash + yearOfBirth;

        return hash;
    }

    
    
    @Override
    public String toString() {
        return "Owner [Name: " + name
            + ", Year of Birth: " + yearOfBirth + "]";
    }
    
    
    
    
    
    
    
    
    
}
