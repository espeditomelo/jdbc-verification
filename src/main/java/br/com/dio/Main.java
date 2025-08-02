package br.com.dio;


import br.com.dio.persistense.entity.*;
import net.datafaker.Faker;
import org.flywaydb.core.Flyway;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;

public class Main {

    public static EmployeeDAO EMPLOYEE_DAO =  new EmployeeDAO();
    public static EmployeeAuditDAO EMPLOYEE_AUDIT_DAO = new EmployeeAuditDAO();
    public static ContactDAO CONTACT_DAO = new ContactDAO();
    public static AccessDAO accessDAO = new AccessDAO();
    public static ModuleDAO moduleDAO = new ModuleDAO();

    private final static Faker faker = new Faker(Locale.of("pt", "BR"));

    public static void migration(){
        Flyway flyway = Flyway.configure()
                .dataSource("jdbc:mysql://localhost:3306/store", "root", "mysql")
                .load();
        //flyway.repair();
        flyway.migrate();
    }

    public static void main(String[] args) {
         migration();

        /* List<EmployeeEntity> employeeEntities = Stream.generate( () -> {
             EmployeeEntity employeeEntity = new EmployeeEntity();
             employeeEntity.setName(faker.name().fullName());
             employeeEntity.setSalary(new BigDecimal(faker.number().digits(4)));
             employeeEntity.setBirthday(OffsetDateTime.now().minusWeeks(faker.number().numberBetween(40, 20)));
             return employeeEntity;
         }).limit(10).toList();

        EMPLOYEE_DAO.insertBatch(employeeEntities); */


//        EmployeeEntity employeeEntity = new EmployeeEntity();
//        employeeEntity.setName("pedro");
//        employeeEntity.setSalary(new BigDecimal("29900"));
//        employeeEntity.setBirthday(OffsetDateTime.now());
//        EMPLOYEE_DAO.insert(employeeEntity);
//        EMPLOYEE_DAO.insertWithProcedure(employeeEntity);

//        EMPLOYEE_DAO.update(4, employeeEntity);

//        EMPLOYEE_DAO.findAll().forEach(System.out::println);

//        System.out.println(EMPLOYEE_DAO.findById(1));
//
//        EMPLOYEE_DAO.delete(4);
//
//        System.out.println(EMPLOYEE_DAO.findById(1));

          //EMPLOYEE_AUDIT_DAO.findAll().forEach(System.out::println);
            /*
            EmployeeEntity employeeEntity = new EmployeeEntity();
            employeeEntity.setName("jao baixista");
            employeeEntity.setSalary(new BigDecimal("39900"));
            employeeEntity.setBirthday(OffsetDateTime.now());
            EmployeeEntity employeeEntityPersisted = EMPLOYEE_DAO.insertWithReturn(employeeEntity);

            ContactEntity contactEntity1 =  new ContactEntity();
            contactEntity1.setDescription("jao@gmail.com");
            contactEntity1.setType("e-mail");
            contactEntity1.setEmployeeEntity(employeeEntityPersisted);
            CONTACT_DAO.insert(contactEntity1);

            ContactEntity contactEntity2 =  new ContactEntity();
            contactEntity2.setDescription("quei@gmail.com");
            contactEntity2.setType("e-mail");
            contactEntity2.setEmployeeEntity(employeeEntityPersisted);
            CONTACT_DAO.insert(contactEntity2);

             */

       //System.out.println(EMPLOYEE_DAO.findByIdWithContact(118));
       // CONTACT_DAO.findByEmployeeId(118).forEach(System.out::println);
       // EMPLOYEE_DAO.findAll().forEach(System.out::println);
       // EMPLOYEE_DAO.findAllWithContacts().forEach(System.out::println);

       // accessDAO.insert(2,1);
        /*
        List<EmployeeEntity> employeeEntities = Stream.generate( () -> {
            EmployeeEntity employeeEntity = new EmployeeEntity();
            employeeEntity.setName(faker.name().fullName());
            employeeEntity.setSalary(new BigDecimal(faker.number().digits(4)));
            employeeEntity.setBirthday(OffsetDateTime.now().minusWeeks(faker.number().numberBetween(40, 20)));
            employeeEntity.setModules(new ArrayList<>());
            int numModule = faker.number().numberBetween(1, 4);
            for(int i = 0; i < numModule; i++){
                ModuleEntity moduleEntity = new ModuleEntity();
                moduleEntity.setId(i + 1);
                employeeEntity.getModules().add(moduleEntity);
            }
            return employeeEntity;
        }).limit(3).toList();


         employeeEntities.forEach(EMPLOYEE_DAO::insert);

         */

        moduleDAO.findAll().forEach(System.out::println);

    }



}