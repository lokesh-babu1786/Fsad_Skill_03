package fsad_skill_03;

import java.util.List;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;

public class App {

    public static void main(String[] args) {

        Configuration config = new Configuration().configure("hibernate.cfg.xml");
        SessionFactory factory = config.buildSessionFactory();
        Session session = factory.openSession();

        Transaction tx = session.beginTransaction();

        // Insert additional products
        session.persist(createProduct("Laptop", "Electronics", 60000, 8));
        session.persist(createProduct("Keyboard", "Accessories", 1500, 40));
        session.persist(createProduct("Mouse", "Accessories", 800, 35));
        session.persist(createProduct("Tablet", "Electronics", 20000, 6));
        session.persist(createProduct("Smart Watch", "Electronics", 7000, 15));

        tx.commit();

        // 1️⃣ Sort by price ASC
        System.out.println("\nPRICE ASCENDING");
        List<Product> asc = session.createQuery(
                "from Product p order by p.price asc", Product.class).list();
        asc.forEach(p -> System.out.println(p.getName()+" "+p.getPrice()));

        // 2️⃣ Sort by price DESC
        System.out.println("\nPRICE DESCENDING");
        List<Product> desc = session.createQuery(
                "from Product p order by p.price desc", Product.class).list();
        desc.forEach(p -> System.out.println(p.getName()+" "+p.getPrice()));

        // 3️⃣ Sort by quantity (highest first)
        System.out.println("\nSORT BY QUANTITY");
        List<Product> qty = session.createQuery(
                "from Product p order by p.quantity desc", Product.class).list();
        qty.forEach(p -> System.out.println(p.getName()+" "+p.getQuantity()));

        // 4️⃣ Pagination
        System.out.println("\nFIRST 3 PRODUCTS");
        List<Product> first3 = session.createQuery("from Product", Product.class)
                .setFirstResult(0)
                .setMaxResults(3)
                .list();
        first3.forEach(p -> System.out.println(p.getName()));

        System.out.println("\nNEXT 3 PRODUCTS");
        List<Product> next3 = session.createQuery("from Product", Product.class)
                .setFirstResult(3)
                .setMaxResults(3)
                .list();
        next3.forEach(p -> System.out.println(p.getName()));

        // 5️⃣ Aggregate Functions
        Long count = session.createQuery("select count(p) from Product p", Long.class)
                .getSingleResult();
        System.out.println("\nTOTAL PRODUCTS: "+count);

        Long countQty = session.createQuery(
                "select count(p) from Product p where p.quantity>0", Long.class)
                .getSingleResult();
        System.out.println("PRODUCTS WITH QUANTITY > 0: "+countQty);

        Double minPrice = session.createQuery(
                "select min(p.price) from Product p", Double.class).getSingleResult();

        Double maxPrice = session.createQuery(
                "select max(p.price) from Product p", Double.class).getSingleResult();

        System.out.println("MIN PRICE: "+minPrice);
        System.out.println("MAX PRICE: "+maxPrice);

        // 6️⃣ GROUP BY
        System.out.println("\nGROUP BY DESCRIPTION");
        List<Object[]> group = session.createQuery(
                "select p.description, count(p) from Product p group by p.description",
                Object[].class).list();

        for(Object[] obj : group) {
            System.out.println(obj[0]+" : "+obj[1]);
        }

        // 7️⃣ WHERE price range
        System.out.println("\nPRICE BETWEEN 1000 AND 10000");
        List<Product> range = session.createQuery(
                "from Product p where p.price between 1000 and 10000",
                Product.class).list();
        range.forEach(p -> System.out.println(p.getName()+" "+p.getPrice()));

        // 8️⃣ LIKE queries
        System.out.println("\nNAME STARTS WITH 'M'");
        session.createQuery("from Product p where p.name like 'M%'", Product.class)
                .list().forEach(p -> System.out.println(p.getName()));

        System.out.println("\nNAME ENDS WITH 's'");
        session.createQuery("from Product p where p.name like '%s'", Product.class)
                .list().forEach(p -> System.out.println(p.getName()));

        System.out.println("\nNAME CONTAINS 'ar'");
        session.createQuery("from Product p where p.name like '%ar%'", Product.class)
                .list().forEach(p -> System.out.println(p.getName()));

        System.out.println("\nNAME LENGTH = 6");
        session.createQuery("from Product p where length(p.name)=6", Product.class)
                .list().forEach(p -> System.out.println(p.getName()));

        session.close();
        factory.close();
    }

    public static Product createProduct(String name,String desc,double price,int qty) {
        Product p = new Product();
        p.setName(name);
        p.setDescription(desc);
        p.setPrice(price);
        p.setQuantity(qty);
        return p;
    }
}