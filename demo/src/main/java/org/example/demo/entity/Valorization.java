package org.example.demo.entity;

public interface Valorization<T> {

    T giveValue(); //give the final value of an item

    T sumValues(); //sum two or more values
    T subtractValues(); //subtract two different values
    T multiplyValues(); //multiply two different values
    double valueInStacks(); //give a final value in function of a price to cover
}
