package com.demo.excel.model;

import jakarta.persistence.*;

@Entity
@Table(name = "table3")
public class Object3 {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @Column(name = "column1")
    private String column1;

    @Column(name = "column2")
    private String column2;

    @Column(name = "column3")
    private String column3;

    @Column(name = "column4")
    private String column4;
}
