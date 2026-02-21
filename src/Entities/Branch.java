package Entities;

import java.util.Objects;

public class Branch {

    private final String branchId;
    private String name;
    private String address;

    public Branch(String branchId, String name, String address) {
        if (branchId == null || branchId.isBlank()) throw new IllegalArgumentException("Branch ID cannot be blank");
        this.branchId = branchId;
        this.name     = name;
        this.address  = address;
    }

    public String getBranchId() { return branchId; }
    public String getName()     { return name; }
    public String getAddress()  { return address; }

    public void setName(String name)       { this.name    = name; }
    public void setAddress(String address) { this.address = address; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Branch)) return false;
        return branchId.equals(((Branch) o).branchId);
    }

    @Override
    public int hashCode() { return Objects.hash(branchId); }

    @Override
    public String toString() {
        return String.format("Branch{id='%s', name='%s', address='%s'}", branchId, name, address);
    }
}
