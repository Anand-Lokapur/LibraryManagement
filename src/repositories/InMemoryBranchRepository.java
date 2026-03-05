package repositories;

import Entities.Branch;
import java.util.*;

public class InMemoryBranchRepository implements BranchRepository {

    private final Map<String, Branch> store = new HashMap<>();

    @Override
    public void save(Branch branch) {
        store.put(branch.getBranchId(), branch);
    }

    @Override
    public Optional<Branch> findById(String branchId) {
        return Optional.ofNullable(store.get(branchId));
    }

    @Override
    public List<Branch> findAll() {
        return new ArrayList<>(store.values());
    }
}
