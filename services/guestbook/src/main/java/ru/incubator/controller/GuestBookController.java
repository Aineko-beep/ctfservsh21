package ru.incubator.controller;

import org.jspecify.annotations.Nullable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.provisioning.JdbcUserDetailsManager;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.view.RedirectView;
import ru.incubator.model.Guest;
import ru.incubator.model.Note;
import ru.incubator.security.provisioning.JdbcUserDetailsManagerExt;
import ru.incubator.service.DbServiceNote;

import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.regex.Pattern;

@Controller
public class GuestBookController {

    @Autowired
    private DbServiceNote dbServiceNote;
    @Autowired
    private UserDetailsService userDetailsService;
    @Autowired
    private JdbcClient jdbcClient;

    private static final Pattern USERNAME_PATTERN = Pattern.compile("^[A-Za-z0-9_\\-.]{3,32}$");
    private static final Pattern NAME_PATTERN = Pattern.compile("^[\\p{L}A-Za-z\\-\\s]{1,64}$");

    @RequestMapping(value = "/msg", method = RequestMethod.GET)
    public String msg(@RequestParam(name = "to") String recipient, ModelMap modelMap) {
        modelMap.put("recipient", recipient);
        return "msg";
    }


    @RequestMapping(value = "/", method = RequestMethod.GET)
    public String index(ModelMap model) {

        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        List<Note> list = dbServiceNote.findForUser(username);
        String firstname = jdbcClient
                .sql("SELECT firstname FROM users WHERE username = :username")
                .param("username", username)
                .query(String.class)
                .optional()
                .orElse(username);

        model.put("firstname", firstname);
        model.put("notes", list);
        return "index";
    }

    @RequestMapping(value = "/regform", method = RequestMethod.GET)
    public String registrationForm() {
        return "regform";
    }

    @RequestMapping(value = "/save", method = RequestMethod.POST)
    public RedirectView saveMessage(@ModelAttribute Note note) {
        note.setUserName(SecurityContextHolder.getContext().getAuthentication().getName());
        dbServiceNote.saveNote(note);
        return new RedirectView("/", true);
    }

    @RequestMapping(value = "/sendto", method = RequestMethod.POST)
    public RedirectView sendTo(@ModelAttribute Note note) {
        String recipient = note.getRecipient();
        if (recipient != null && ((JdbcUserDetailsManager) userDetailsService).userExists(recipient)) {
            note.setUserName(SecurityContextHolder.getContext().getAuthentication().getName());
            dbServiceNote.saveNote(note);
        }
        return new RedirectView("/", true);
    }

    @RequestMapping(value = "/login", method = RequestMethod.GET)
    public String login() {
        return "login";
    }

    @RequestMapping(value = "/regform", method = RequestMethod.POST)
    public String regform(@RequestParam("username") String username, @RequestParam("password") String password, @RequestParam("firstname") String firstname, @RequestParam("lastname") String lastname, ModelMap modelMap) {
        if (!isRegistrationInputValid(username, password, firstname, lastname)) {
            modelMap.put("username", username);
            return "registration_error";
        }
        if (((JdbcUserDetailsManagerExt) userDetailsService).userExists(username)) {
            modelMap.put("username", username);
            return "registration_error";
        }
        Collection<GrantedAuthority> grantedAuthorities = new HashSet<>();
        grantedAuthorities.add(new GrantedAuthority() {
            @Override
            public @Nullable String getAuthority() {
                return "ROLE_USER";
            }
        });
        Guest guest = new Guest(username, String.format("{bcrypt}%s", new BCryptPasswordEncoder().encode(password)), grantedAuthorities);
        ((JdbcUserDetailsManagerExt) userDetailsService).createUser(guest, firstname, lastname);

        modelMap.put("username", username);
        modelMap.put("firstname", firstname);
        modelMap.put("lastname", lastname);
        return "registred";
    }

    @RequestMapping(value = "/deluser", method = RequestMethod.POST)
    public RedirectView deleteUser(){
        ((JdbcUserDetailsManagerExt) userDetailsService).deleteUser(SecurityContextHolder.getContext().getAuthentication().getName());
        return new RedirectView("/logout");
    }

    private boolean isRegistrationInputValid(String username, String password, String firstname, String lastname) {
        if (username == null || password == null || firstname == null || lastname == null) {
            return false;
        }
        if (password.length() < 8 || password.length() > 128) {
            return false;
        }
        return USERNAME_PATTERN.matcher(username).matches()
                && NAME_PATTERN.matcher(firstname).matches()
                && NAME_PATTERN.matcher(lastname).matches();
    }

}
