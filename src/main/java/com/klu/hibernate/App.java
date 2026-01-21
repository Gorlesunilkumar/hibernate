package com.klu.hibernate;

import java.util.List;

import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.boot.Metadata;
import org.hibernate.boot.MetadataSources;
import org.hibernate.boot.registry.StandardServiceRegistry;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;
import org.hibernate.criterion.Restrictions;
import org.hibernate.query.Query;

public class App {
    public static void main(String[] args) {

        System.out.println("Hello World!");

        // Load Hibernate configuration
        StandardServiceRegistry ssr =
            new StandardServiceRegistryBuilder()
                .configure("hibernate.cfg.xml")
                .build();

        Metadata md = new MetadataSources(ssr)
                .getMetadataBuilder()
                .build();

        SessionFactory sf = md.getSessionFactoryBuilder().build();
        Session s = sf.openSession();

        Transaction t;

        // Create Employee object
        Employee e1 = new Employee();
        e1.setName("name1");
        e1.setSalary(70000);

        // INSERT
        t = s.beginTransaction();
        s.save(e1);
        t.commit();

        System.out.println("CRUD Successfully");

        // HCQL (Hibernate Criteria - Deprecated)
        Criteria c = s.createCriteria(Employee.class);
        c.add(Restrictions.gt("id", 1));
        List<Employee> employees = c.list();
        System.out.println(employees);

        // JPQL using positional parameter (?1)
        Query<Employee> q =
            s.createQuery(
                "from Employee e where e.id > ?1 order by e.name ASC",
                Employee.class
            );

        q.setParameter(1, 1);   // ?1 = 1
        employees = q.getResultList();

        for (Employee emp : employees) {
            System.out.println(emp);
        }

        // Native SQL - SUM
        Number total =
            (Number) s.createNativeQuery(
                "select sum(salary) from employee where id > 2"
            ).getSingleResult();

        System.out.println("Total Salary: " + total.doubleValue());

        // Close resources
        s.close();
        sf.close();
    }
}
