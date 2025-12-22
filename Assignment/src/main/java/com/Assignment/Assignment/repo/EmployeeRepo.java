package com.Assignment.Assignment.repo;

import com.Assignment.Assignment.model.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EmployeeRepo extends JpaRepository<Employee,Integer>{

    @Query("SELECT "+
            "COUNT(e) AS Total_Count, "+
            "SUM(CASE WHEN e.status='ACTIVE' then 1 else 0 END), "+
            "SUM(CASE WHEN e.status='INACTIVE' then 1 else 0 END) "+
            "FROM Employee AS e"
    )
    List<Object[]> getEmployeesCount();

    @Query("SELECT "+
            "e "+
            "FROM Employee AS e "+
            "WHERE e.empCode = :code "+
            "OR e.nic = :nic "+
            "OR e.empFirstName = :name "+
            "OR e.status = :status"
    )
    List<Employee> flterEmp(@Param("code") String code,
                                     @Param("nic") String nic,
                                     @Param("name") String name,
                                     @Param("status") String status);

}
