package repositories;

import Entities.Branch;
import java.util.List;
import java.util.Optional;

public interface BranchRepository {
    void save(Branch branch);
    Optional<Branch> findById(String branchId);
    List<Branch> findAll();
}
