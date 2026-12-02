package com.railmadad.config;

import com.railmadad.entity.*;
import com.railmadad.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.util.Set;

@Configuration
public class DemoDataSeeder {
    @Bean
    CommandLineRunner seed(UserRepository users, DepartmentRepository deps, CategoryRepository cats, SubcategoryRepository subs, RoutingRuleRepository rules, PasswordEncoder enc) {
        return args -> {
            Department housekeeping = dept(deps, "Housekeeping", "Coach and cleanliness services");
            Department security = dept(deps, "Security", "Passenger safety and security");
            Department catering = dept(deps, "Catering", "Food and catering services");
            Department medical = dept(deps, "Medical Assistance", "Medical support");
            Department coach = dept(deps, "Coach Services", "Coach, seat and berth services");
            Department onboard = dept(deps, "On-board Services", "Water and toilet services");
            Department electrical = dept(deps, "Electrical Services", "Electrical equipment");

            Category clean = cat(cats, "Cleanliness");
            Category sec = cat(cats, "Security");
            Category food = cat(cats, "Food");
            Category med = cat(cats, "Medical");
            Category seat = cat(cats, "Coach / Seat");
            Category water = cat(cats, "Water / Toilet");
            Category elec = cat(cats, "Electrical");
            Category other = cat(cats, "Other");

            sub(subs, "Coach cleanliness", clean);
            sub(subs, "Toilet cleanliness", clean);
            sub(subs, "Theft", sec);
            sub(subs, "Safety/security", sec);
            sub(subs, "Food/catering", food);
            sub(subs, "Medical assistance", med);
            sub(subs, "Seat/berth/coach issue", seat);

            rule(rules, "Cleanliness", housekeeping);
            rule(rules, "Security", security);
            rule(rules, "Food", catering);
            rule(rules, "Medical", medical);
            rule(rules, "Coach / Seat", coach);
            rule(rules, "Water / Toilet", onboard);
            rule(rules, "Electrical", electrical);

            if (!users.existsByEmail("admin@railmadad.local")) {
                user(users, enc, "admin@railmadad.local", "Admin User", "admin123", Enums.Role.ADMIN);
            }
            if (!users.existsByEmail("officer@railmadad.local")) {
                user(users, enc, "officer@railmadad.local", "Demo Officer", "officer123", Enums.Role.OFFICER);
            }
            if (!users.existsByEmail("passenger@railmadad.local")) {
                user(users, enc, "passenger@railmadad.local", "Demo Passenger", "passenger123", Enums.Role.PASSENGER);
            }
            if (!users.existsByEmail("guest@railmadad.local")) {
                user(users, enc, "guest@railmadad.local", "Guest Passenger", "guest123", Enums.Role.PASSENGER);
            }
        };
    }

    Department dept(DepartmentRepository r, String n, String d) {
        return r.findByNameIgnoreCase(n).orElseGet(() -> {
            Department x = new Department();
            x.setName(n);
            x.setDescription(d);
            return r.save(x);
        });
    }

    Category cat(CategoryRepository r, String n) {
        return r.findByNameIgnoreCase(n).orElseGet(() -> {
            Category x = new Category();
            x.setName(n);
            return r.save(x);
        });
    }

    void sub(SubcategoryRepository r, String n, Category c) {
        if (r.findByNameIgnoreCaseAndCategory_NameIgnoreCase(n, c.getName()).isEmpty()) {
            Subcategory x = new Subcategory();
            x.setName(n);
            x.setCategory(c);
            r.save(x);
        }
    }

    void rule(RoutingRuleRepository r, String c, Department d) {
        if (r.findByCategoryIgnoreCaseAndActiveTrueOrderByPriorityAsc(c).isEmpty()) {
            RoutingRule x = new RoutingRule();
            x.setCategory(c);
            x.setDepartment(d);
            x.setPriority(1);
            x.setActive(true);
            r.save(x);
        }
    }

    void user(UserRepository r, PasswordEncoder e, String mail, String name, String pass, Enums.Role role) {
        User u = new User();
        u.setEmail(mail);
        u.setFullName(name);
        u.setPassword(e.encode(pass));
        u.setRoles(Set.of(role));
        r.save(u);
    }
}
