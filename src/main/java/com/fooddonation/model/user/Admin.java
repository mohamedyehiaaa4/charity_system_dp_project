package com.fooddonation.model.user;

import com.fooddonation.notification.ChannelType;

/** ADM-1: manages users and roles. */
public class Admin extends User {

    public Admin() {
        super(Role.ADMIN);
    }

    public Admin(String name, String email, String phone, String address, ChannelType preferredChannel) {
        super(name, email, phone, address, Role.ADMIN, preferredChannel);
    }
}
