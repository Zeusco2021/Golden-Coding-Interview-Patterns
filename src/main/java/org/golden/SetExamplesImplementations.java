package org.golden;

import java.util.*;

public class SetExamplesImplementations {

    public static void main(String args[]){

        //treeSet.stream().forEach(System.out::println);
        Set<String> treeSet = new TreeSet<>();
        treeSet.add("Zeta");
        treeSet.add("Alpha");
        treeSet.add("Beta");
        treeSet.add("Epsilon");

        //Set<String> productos = new LinkedHashSet<>();
        Set<String> productos = new TreeSet<>();
        productos.add("Music Amazon");
        productos.add("Smart TV");
        productos.add("Amazon Prime");
        productos.add("Zeta Amazon");
        productos.add("Alexa");


        for(String e: treeSet){
            System.out.println(e);
        }
        System.out.println("___________________________________________");

        productos.stream().forEach(System.out::println);


    }
}
