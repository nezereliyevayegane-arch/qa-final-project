package org.example;

import config.ConfigReader;

/**
 * Hello world!
 *
 */
public class App 
{
    public static void main( String[] args )
    {
        System.out.println(ConfigReader.get("browser"));
    }
}
