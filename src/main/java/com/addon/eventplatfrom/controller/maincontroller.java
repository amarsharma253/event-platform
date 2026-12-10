package com.addon.eventplatfrom.controller;

import com.addon.eventplatform.model1.*;
import com.addon.eventplatform.repository.*;
import com.addon.eventplatform.serivce.platformservice;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.PrintWriter;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Controller
public class maincontroller {

    @Autowired private organizationrepository orgRepo;
    @Autowired private eventrepository eventRepo;
    @Autowired private formfieldrepository fieldRepo;
    @Autowired private ticketcategoryrepository ticketRepo;
    @Autowired private registrationrepository regRepo;
    @Autowired private platformservice service;

    // ==================== 1. AUTHENTICATION ====================
    @GetMapping("/")
    public String home(HttpSession session) {
        return session.getAttribute("orgId") != null ? "redirect:/dashboard" : "redirect:/login";
    }

    @GetMapping("/signup")
    public String signupPage() { return "signup"; }

    @PostMapping("/signup")
    public String doSignup(@RequestParam String name, @RequestParam String email,
                           @RequestParam String phone, @RequestParam String password,
                           @RequestParam(required = false) String description,
                           @RequestParam(required = false) MultipartFile logo, Model model) {
        if (orgRepo.findByEmail(email).isPresent()) {
            model.addAttribute("error", "Email already registered!");
            return "signup";
        }
        organization org = new organization();
        org.setName(name);
        org.setEmail(email);
        org.setPhone(phone);
        org.setPassword(service.hashPassword(password));
        org.setDescription(description);
        org.setLogoUrl(service.saveFile(logo));
        orgRepo.save(org);
        return "redirect:/login?registered=true";
    }

    @GetMapping("/login")
    public String loginPage() { return "login"; }

    @PostMapping("/login")
    public String doLogin(@RequestParam String email, @RequestParam String password,
                          HttpSession session, Model model) {
        Optional<organization> opt = orgRepo.findByEmail(email);
        if (opt.isPresent() && opt.get().getPassword().equals(service.hashPassword(password))) {
            session.setAttribute("orgId", opt.get().getId());
            session.setAttribute("orgName", opt.get().getName());
            return "redirect:/dashboard";
        }
        model.addAttribute("error", "Invalid email or password!");
        return "login";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }

    private organization getLoggedOrg(HttpSession session) {
        Long orgId = (Long) session.getAttribute("orgId");
        return orgId == null ? null : orgRepo.findById(orgId).orElse(null);
    }

    private boolean isOwner(event ev, organization org) {
        return ev != null && org != null && ev.getOrganization().getId().equals(org.getId());
    }

    // ==================== 2. ORGANIZATION DASHBOARD ====================
    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) {
        organization org = getLoggedOrg(session);
        if (org == null) return "redirect:/login";

        List<event> allEvents = eventRepo.findByOrganizationIdOrderByIdDesc(org.getId());
        String today = LocalDate.now().toString();

        List<event> upcoming = allEvents.stream()
                .filter(e -> e.getEventDate() != null && e.getEventDate().compareTo(today) >= 0)
                .toList();
        List<event> past = allEvents.stream()
                .filter(e -> e.getEventDate() != null && e.getEventDate().compareTo(today) < 0)
                .toList();
        long activeEvents = allEvents.stream().filter(e -> "PUBLISHED".equals(e.getStatus())).count();
        List<registration> recentRegs = regRepo.findByEventOrganizationIdOrderByRegisteredAtDesc(org.getId())
                .stream().limit(10).toList();

        model.addAttribute("org", org);
        model.addAttribute("totalEvents", allEvents.size());
        model.addAttribute("activeEvents", activeEvents);
        model.addAttribute("totalRegistrations", regRepo.countByEventOrganizationId(org.getId()));
        model.addAttribute("upcomingEvents", upcoming);
        model.addAttribute("pastEvents", past);
        model.addAttribute("allEvents", allEvents);
        model.addAttribute("recentRegs", recentRegs);
        return "dashboard";
    }

    // ==================== 3. EVENT CREATION & EDIT ====================
    @GetMapping("/events/new")
    public String newEventPage(HttpSession session, Model model) {
        if (getLoggedOrg(session) == null) return "redirect:/login";
        model.addAttribute("event", new event());
        return "event_form";
    }

    @PostMapping("/events/save")
    public String saveEvent(@RequestParam(required = false) Long id,
                          @RequestParam String name, @RequestParam String description,
                          @RequestParam String category, @RequestParam String eventDate,
                          @RequestParam String startTime, @RequestParam String endTime,
                          @RequestParam String mode, @RequestParam String venue,
                          @RequestParam String organizerName, @RequestParam String contactInfo,
                          @RequestParam(required = false) MultipartFile banner,
                          @RequestParam(required = false) MultipartFile logo,
                          HttpSession session) {
        organization org = getLoggedOrg(session);
        if (org == null) return "redirect:/login";

        event ev = (id != null) ? eventRepo.findById(id).orElse(new event()) : new event();
        if (id != null && !isOwner(ev, org)) return "redirect:/dashboard";

        if (ev.getId() == null) {
            ev.setOrganization(org);
            ev.setSlug(service.generateSlug(name));
            ev.setPageHeading(name);
            ev.setAboutSection(description);
        }
        ev.setName(name);
        ev.setDescription(description);
        ev.setCategory(category);
        ev.setEventDate(eventDate);
        ev.setStartTime(startTime);
        ev.setEndTime(endTime);
        ev.setMode(mode);
        ev.setVenue(venue);
        ev.setOrganizerName(organizerName);
        ev.setContactInfo(contactInfo);

        String bUrl = service.saveFile(banner);
        if (bUrl != null) ev.setBannerUrl(bUrl);
        String lUrl = service.saveFile(logo);
        if (lUrl != null) ev.setLogoUrl(lUrl);

        event saved = eventRepo.save(ev);

        // Add default form fields on first create
        if (id == null) {
            fieldRepo.save(new formfield(null, saved, "Full Name", "text", true, "", 1));
            fieldRepo.save(new formfield(null, saved, "Email Address", "email", true, "", 2));
            fieldRepo.save(new formfield(null, saved, "Phone Number", "tel", true, "", 3));
            ticketRepo.save(new ticketcategory(null, saved, "General Pass", 100, 0,
                    LocalDate.now().toString(), eventDate));
        }
        return "redirect:/events/" + saved.getId() + "/manage";
    }

    // ==================== 4, 5, 6, 9. EVENT MANAGEMENT & BUILDERS ====================
    @GetMapping("/events/{id}/manage")
    public String manageEvent(@PathVariable Long id,
                              @RequestParam(required = false) String search,
                              @RequestParam(required = false) Long ticketFilter,
                              @RequestParam(required = false) String dateFilter,
                              HttpSession session, Model model) {
        organization org = getLoggedOrg(session);
        if (org == null) return "redirect:/login";
        event ev = eventRepo.findById(id).orElse(null);
        if (!isOwner(ev, org)) return "redirect:/dashboard";

        List<formfield> fields = fieldRepo.findByEventIdOrderBySortOrderAsc(id);
        List<ticketcategory> tickets = ticketRepo.findByEventId(id);
        List<registration> regs = regRepo.findByEventIdOrderByRegisteredAtDesc(id);

        // Search & Filter
        if (search != null && !search.isBlank()) {
            String q = search.toLowerCase();
            regs = regs.stream().filter(r ->
                    (r.getParticipantName() != null && r.getParticipantName().toLowerCase().contains(q)) ||
                    (r.getParticipantEmail() != null && r.getParticipantEmail().toLowerCase().contains(q)) ||
                    (r.getParticipantPhone() != null && r.getParticipantPhone().contains(q))
            ).toList();
        }
        if (ticketFilter != null) {
            regs = regs.stream().filter(r -> r.getTicketCategory().getId().equals(ticketFilter)).toList();
        }
        if (dateFilter != null && !dateFilter.isBlank()) {
            regs = regs.stream().filter(r -> r.getRegisteredAt().toLocalDate().toString().equals(dateFilter)).toList();
        }

        int totalCapacity = tickets.stream().mapToInt(ticketcategory::getCapacity).sum();
        int totalBooked = tickets.stream().mapToInt(ticketcategory::getBookedCount).sum();

        model.addAttribute("event", ev);
        model.addAttribute("fields", fields);
        model.addAttribute("tickets", tickets);
        model.addAttribute("registrations", regs);
        model.addAttribute("totalCapacity", totalCapacity);
        model.addAttribute("totalBooked", totalBooked);
        model.addAttribute("remainingSeats", Math.max(0, totalCapacity - totalBooked));
        model.addAttribute("sectionsList", Arrays.asList(ev.getSectionOrder().split(",")));
        return "event_manage";
    }

    // Module 4: Save Landing Page Builder
    @PostMapping("/events/{id}/landing")
    public String saveLanding(@PathVariable Long id,
                              @RequestParam String pageHeading, @RequestParam String themeColor,
                              @RequestParam String fontFamily, @RequestParam String highlights,
                              @RequestParam String aboutSection, @RequestParam String scheduleSection,
                              @RequestParam String speakersSection, @RequestParam String sponsorsSection,
                              @RequestParam String faqsSection,
                              @RequestParam(required = false) MultipartFile customBanner,
                              HttpSession session) {
        organization org = getLoggedOrg(session);
        event ev = eventRepo.findById(id).orElse(null);
        if (!isOwner(ev, org)) return "redirect:/dashboard";

        ev.setPageHeading(pageHeading);
        ev.setThemeColor(themeColor);
        ev.setFontFamily(fontFamily);
        ev.setHighlights(highlights);
        ev.setAboutSection(aboutSection);
        ev.setScheduleSection(scheduleSection);
        ev.setSpeakersSection(speakersSection);
        ev.setSponsorsSection(sponsorsSection);
        ev.setFaqsSection(faqsSection);
        String bUrl = service.saveFile(customBanner);
        if (bUrl != null) ev.setBannerUrl(bUrl);

        eventRepo.save(ev);
        return "redirect:/events/" + id + "/manage?tab=landing";
    }

    // Module 4: Reorder or Remove/Restore Section
    @PostMapping("/events/{id}/section-order")
    public String updateSectionOrder(@PathVariable Long id, @RequestParam String section,
                                     @RequestParam String action, HttpSession session) {
        organization org = getLoggedOrg(session);
        event ev = eventRepo.findById(id).orElse(null);
        if (!isOwner(ev, org)) return "redirect:/dashboard";

        List<String> list = new ArrayList<>(Arrays.asList(ev.getSectionOrder().split(",")));
        list.removeIf(String::isBlank);
        int idx = list.indexOf(section);

        if ("UP".equals(action) && idx > 0) {
            Collections.swap(list, idx, idx - 1);
        } else if ("DOWN".equals(action) && idx >= 0 && idx < list.size() - 1) {
            Collections.swap(list, idx, idx + 1);
        } else if ("REMOVE".equals(action) && idx >= 0) {
            list.remove(idx);
        } else if ("RESET".equals(action)) {
            list = Arrays.asList("ABOUT", "SCHEDULE", "SPEAKERS", "SPONSORS", "VENUE", "FAQS", "CONTACT");
        }
        ev.setSectionOrder(String.join(",", list));
        eventRepo.save(ev);
        return "redirect:/events/" + id + "/manage?tab=landing";
    }

    // Module 5: Add / Delete Form Field
    @PostMapping("/events/{id}/fields/add")
    public String addField(@PathVariable Long id, @RequestParam String label,
                           @RequestParam String fieldType,
                           @RequestParam(defaultValue = "false") boolean required,
                           @RequestParam(required = false) String optionsCsv,
                           HttpSession session) {
        organization org = getLoggedOrg(session);
        event ev = eventRepo.findById(id).orElse(null);
        if (!isOwner(ev, org)) return "redirect:/dashboard";

        int nextOrder = fieldRepo.findByEventIdOrderBySortOrderAsc(id).size() + 1;
        fieldRepo.save(new formfield(null, ev, label, fieldType, required, optionsCsv, nextOrder));
        return "redirect:/events/" + id + "/manage?tab=form";
    }

    @PostMapping("/events/{id}/fields/{fieldId}/delete")
    public String deleteField(@PathVariable Long id, @PathVariable Long fieldId, HttpSession session) {
        organization org = getLoggedOrg(session);
        event ev = eventRepo.findById(id).orElse(null);
        if (!isOwner(ev, org)) return "redirect:/dashboard";
        fieldRepo.deleteById(fieldId);
        return "redirect:/events/" + id + "/manage?tab=form";
    }

    // Module 6: Add / Delete Ticket Category
    @PostMapping("/events/{id}/tickets/add")
    public String addTicket(@PathVariable Long id, @RequestParam String name,
                            @RequestParam int capacity, @RequestParam String regStartDate,
                            @RequestParam String regEndDate, HttpSession session) {
        organization org = getLoggedOrg(session);
        event ev = eventRepo.findById(id).orElse(null);
        if (!isOwner(ev, org)) return "redirect:/dashboard";

        ticketRepo.save(new ticketcategory(null, ev, name, capacity, 0, regStartDate, regEndDate));
        return "redirect:/events/" + id + "/manage?tab=tickets";
    }

    @PostMapping("/events/{id}/tickets/{ticketId}/delete")
    public String deleteTicket(@PathVariable Long id, @PathVariable Long ticketId, HttpSession session) {
        organization org = getLoggedOrg(session);
        event ev = eventRepo.findById(id).orElse(null);
        if (!isOwner(ev, org)) return "redirect:/dashboard";
        ticketRepo.deleteById(ticketId);
        return "redirect:/events/" + id + "/manage?tab=tickets";
    }

    // Module 7 & 9: Event Actions (Publish / Unpublish / Close / Cancel / Delete)
    @PostMapping("/events/{id}/status")
    public String changeStatus(@PathVariable Long id, @RequestParam String status, HttpSession session) {
        organization org = getLoggedOrg(session);
        event ev = eventRepo.findById(id).orElse(null);
        if (!isOwner(ev, org)) return "redirect:/dashboard";

        if ("DELETE".equals(status)) {
            eventRepo.delete(ev);
            return "redirect:/dashboard";
        }
        ev.setStatus(status);
        eventRepo.save(ev);
        return "redirect:/events/" + id + "/manage";
    }

    // Module 9: Export Participants to CSV
    @GetMapping("/events/{id}/export-csv")
    public void exportCsv(@PathVariable Long id, HttpSession session, HttpServletResponse response) throws Exception {
        organization org = getLoggedOrg(session);
        event ev = eventRepo.findById(id).orElse(null);
        if (!isOwner(ev, org)) return;

        response.setContentType("text/csv");
        response.setHeader("Content-Disposition", "attachment; filename=\"" + ev.getSlug() + "-participants.csv\"");
        PrintWriter writer = response.getWriter();
        writer.println("Registration ID,Name,Email,Phone,Ticket Category,Registered At,Responses");

        for (registration r : regRepo.findByEventIdOrderByRegisteredAtDesc(id)) {
            writer.printf("\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\"%n",
                    r.getRegistrationCode(), r.getParticipantName(), r.getParticipantEmail(),
                    r.getParticipantPhone(), r.getTicketCategory().getName(),
                    r.getRegisteredAt().toString(),
                    r.getFormResponsesJson().replace("\"", "'"));
        }
        writer.flush();
    }

    // ==================== 4 (Preview) & 7, 8. PUBLIC LANDING PAGE & REGISTRATION ====================
    @GetMapping("/events/{id}/preview")
    public String previewLanding(@PathVariable Long id, HttpSession session, Model model) {
        organization org = getLoggedOrg(session);
        event ev = eventRepo.findById(id).orElse(null);
        if (!isOwner(ev, org)) return "redirect:/dashboard";
        return renderPublicEvent(ev, true, model);
    }

    @GetMapping("/event/{slug}")
    public String publicEventPage(@PathVariable String slug, Model model) {
        event ev = eventRepo.findBySlug(slug).orElse(null);
        if (ev == null || !"PUBLISHED".equals(ev.getStatus())) {
            model.addAttribute("message", "This event is not published or does not exist.");
            return "error_page";
        }
        return renderPublicEvent(ev, false, model);
    }

    private String renderPublicEvent(event ev, boolean isPreview, Model model) {
        List<formfield> fields = fieldRepo.findByEventIdOrderBySortOrderAsc(ev.getId());
        List<ticketcategory> tickets = ticketRepo.findByEventId(ev.getId());
        int totalRemaining = tickets.stream().mapToInt(ticketcategory::getRemainingSeats).sum();

        model.addAttribute("event", ev);
        model.addAttribute("fields", fields);
        model.addAttribute("tickets", tickets);
        model.addAttribute("totalRemaining", totalRemaining);
        model.addAttribute("isPreview", isPreview);
        model.addAttribute("sectionsList", Arrays.asList(ev.getSectionOrder().split(",")));
        return "public_event";
    }

    @PostMapping("/event/{slug}/register")
    public String registerParticipant(@PathVariable String slug,
                                    @RequestParam Long ticketCategoryId,
                                    @RequestParam Map<String, String> allParams,
                                    Model model) throws Exception {
        event ev = eventRepo.findBySlug(slug).orElse(null);
        if (ev == null || !"PUBLISHED".equals(ev.getStatus())) {
            model.addAttribute("message", "Registrations are closed for this event.");
            return "error_page";
        }

        ticketcategory ticket = ticketRepo.findById(ticketCategoryId).orElse(null);
        String today = LocalDate.now().toString();
        if (ticket == null || ticket.getRemainingSeats() <= 0 ||
            (ticket.getRegEndDate() != null && !ticket.getRegEndDate().isBlank() && today.compareTo(ticket.getRegEndDate()) > 0)) {
            model.addAttribute("message", "Selected ticket category is sold out or registration window has ended.");
            return "error_page";
        }

        // Extract standard fields & store all dynamic responses
        Map<String, String> cleanResponses = new LinkedHashMap<>();
        String pName = "Participant", pEmail = "", pPhone = "";

        for (formfield f : fieldRepo.findByEventIdOrderBySortOrderAsc(ev.getId())) {
            String val = allParams.getOrDefault("field_" + f.getId(), "");
            if (f.isRequired() && val.isBlank()) {
                model.addAttribute("message", "Missing required field: " + f.getLabel());
                return "error_page";
            }
            cleanResponses.put(f.getLabel(), val);
            String lbl = f.getLabel().toLowerCase();
            if (lbl.contains("name") && pName.equals("Participant")) pName = val;
            if (f.getFieldType().equals("email") || lbl.contains("email")) pEmail = val;
            if (f.getFieldType().equals("tel") || lbl.contains("phone")) pPhone = val;
        }

        ticket.setBookedCount(ticket.getBookedCount() + 1);
        ticketRepo.save(ticket);

        String regCode = "REG-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        registration reg = new registration();
        reg.setRegistrationCode(regCode);
        reg.setEvent(ev);
        reg.setTicketCategory(ticket);
        reg.setParticipantName(pName);
        reg.setParticipantEmail(pEmail);
        reg.setParticipantPhone(pPhone);
        reg.setFormResponsesJson(new ObjectMapper().writeValueAsString(cleanResponses));
        regRepo.save(reg);

        service.sendConfirmationEmail(pEmail, pName, ev.getName(), regCode, ticket.getName());

        model.addAttribute("event", ev);
        model.addAttribute("reg", reg);
        model.addAttribute("responses", cleanResponses);
        return "confirmation";
    }
}
