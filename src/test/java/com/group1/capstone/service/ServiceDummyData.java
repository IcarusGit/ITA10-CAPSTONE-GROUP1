package com.group1.capstone.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.group1.capstone.model.entity.Cargo;
import com.group1.capstone.model.entity.Port;
import com.group1.capstone.model.entity.Status;
import com.group1.capstone.model.entity.User;

@Service
public class ServiceDummyData {
    public List<User> dummyUserList() {
        List<User> userList = new ArrayList<>();

        User user = new User();

        user.setId(1);
        user.setFirstName("Ica");
        user.setLastName("Rus");
        user.setUsername("IcaRus");
        user.setEmail("icarus@gmail.com");
        user.setRole("Admin");
        user.setContactNumber("096000000000");
        user.setPassword("xxxxxxxxx");

        userList.add(user);

        user = new User();

        user.setId(2);
        user.setFirstName("Sebas");
        user.setLastName("Tian");
        user.setUsername("SebasTian");
        user.setEmail("seabstian@gmail.com");
        user.setRole("User");
        user.setContactNumber("096000000001");
        user.setPassword("xxxxxxxxx");

        userList.add(user);

        user = new User();

        user.setId(2);
        user.setFirstName("Jos");
        user.setLastName("On");
        user.setUsername("JosOn");
        user.setEmail("joson@gmail.com");
        user.setRole("User");
        user.setContactNumber("096000000002");
        user.setPassword("xxxxxxxxx");

        userList.add(user);
        return userList;
    }

    public User dummyUpdatedUser() {
        User updatedUser = dummyUserList().get(1);

        updatedUser.setContactNumber("096000000003");

        return updatedUser;
    }

    public List<Cargo> dummyCargoList() {
        List<Cargo> cargoList = new ArrayList<>();

        Cargo cargo = new Cargo();

        cargo.setId(1);
        cargo.setName("Bombs Cargo");
        cargo.setDescriptions("This container contains explosives");
        cargo.setWeight(1000);
        cargo.setStatus(dummyStatusList().get(0));
        cargo.setOrigin(dummyPortsList().get(0));
        cargo.setDestination(dummyPortsList().get(1));
        cargo.setShipper(dummyUserList().get(1));
        cargo.setConsignee(dummyUserList().get(2));
        cargoList.add(cargo);

        cargo = new Cargo();

        cargo.setId(2);
        cargo.setName("Bombs Cargo");
        cargo.setDescriptions("This container contains explosives");
        cargo.setWeight(1000);
        cargo.setStatus(dummyStatusList().get(1));
        cargo.setOrigin(dummyPortsList().get(0));
        cargo.setDestination(dummyPortsList().get(1));
        cargo.setShipper(dummyUserList().get(1));
        cargo.setConsignee(dummyUserList().get(2));

        cargoList.add(cargo);

        cargo = new Cargo();

        cargo.setId(3);
        cargo.setName("Bombs Cargo");
        cargo.setDescriptions("This container contains explosives");
        cargo.setWeight(1000);
        cargo.setStatus(dummyStatusList().get(2));
        cargo.setOrigin(dummyPortsList().get(0));
        cargo.setDestination(dummyPortsList().get(1));
        cargo.setShipper(dummyUserList().get(1));
        cargo.setConsignee(dummyUserList().get(2));

        cargoList.add(cargo);

        return cargoList;
    }

    public List<Status> dummyStatusList() {
        List<Status> statusList = new ArrayList<>();

        Status status = new Status();

        status.setId(1);
        status.setStatusCode("PND");
        status.setStatusType("Pending");
        statusList.add(status);

        status = new Status();

        status.setId(2);
        status.setStatusCode("In-Process");
        status.setStatusType("PRC");
        statusList.add(status);

        status = new Status();

        status.setId(3);
        status.setStatusCode("Loaded");
        status.setStatusType("LOD");
        statusList.add(status);

        return statusList;
    }

    public List<Port> dummyPortsList() {
        List<Port> portList = new ArrayList<>();

        Port port = new Port();

        port.setPortCode("MNL");
        port.setPortLocation("Manila");
        portList.add(port);

        port = new Port();

        port.setPortCode("HKG");
        port.setPortLocation("Hong Kong");
        portList.add(port);

        return portList;
    }
}
