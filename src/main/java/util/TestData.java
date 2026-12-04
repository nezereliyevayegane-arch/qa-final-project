package util;

import com.github.javafaker.Faker;

public class TestData {
    public static String randomEmail(){
        Faker faker = new Faker();
        String email = faker.name().firstName() + "." + faker.name().lastName() + "@parabola.az";
        return email;
    }

}
