package com.cortex.inbox.controller;

import com.cortex.inbox.domain.InboxStatus;
import com.cortex.inbox.dto.InboxCaptureForm;
import com.cortex.inbox.service.InboxService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

/**
 * 인박스 화면 컨트롤러 (SCR-02, DOC-06 FEAT-07).
 */
@Controller
@RequestMapping("/inbox")
@RequiredArgsConstructor
public class InboxController {

    private final InboxService inboxService;

    @GetMapping
    public String list(@RequestParam(required = false) InboxStatus status, Model model) {
        InboxStatus active = (status == null) ? InboxStatus.INBOX : status;

        model.addAttribute("items", inboxService.list(active));
        model.addAttribute("activeStatus", active);
        model.addAttribute("counts", inboxService.counts());
        model.addAttribute("form", new InboxCaptureForm());
        return "inbox/list";
    }

    @PostMapping
    public String register(@Valid @ModelAttribute("form") InboxCaptureForm form,
                           BindingResult binding,
                           Model model) {
        if (binding.hasErrors()) {
            model.addAttribute("items", inboxService.list(InboxStatus.INBOX));
            model.addAttribute("activeStatus", InboxStatus.INBOX);
            model.addAttribute("counts", inboxService.counts());
            return "inbox/list";
        }
        inboxService.register(form);
        return "redirect:/inbox";
    }

    @PostMapping("/{id}/archive")
    public String archive(@PathVariable Long id) {
        inboxService.archive(id);
        return "redirect:/inbox";
    }

    @PostMapping("/{id}/promote")
    public String promote(@PathVariable Long id) {
        Long conceptId = inboxService.promote(id);
        return "redirect:/concepts/" + conceptId + "/edit";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id) {
        inboxService.delete(id);
        return "redirect:/inbox";
    }
}
