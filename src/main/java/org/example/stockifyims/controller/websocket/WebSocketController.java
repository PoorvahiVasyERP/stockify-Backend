package org.example.stockifyims.controller.websocket;

import org.example.stockifyims.entity.CommentVo;
import org.example.stockifyims.service.comment.CommentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/api/comments")
public class WebSocketController {
    @Autowired
    private CommentService commentService;
    @Autowired
    private SimpMessagingTemplate simpMessagingTemplate;

    @Autowired
    private org.example.stockifyims.repository.notification.NotificationRepository notificationRepository;

    @MessageMapping("/comment")
    public void sendComment(CommentVo commentVo) {
        CommentVo saved = commentService.saveComment(commentVo);

        String destination = "/topic/comments/"
                + commentVo.getModuleType() + "/"
                + commentVo.getModuleId();
        simpMessagingTemplate.convertAndSend(destination, saved);

        java.util.regex.Matcher matcher = java.util.regex.Pattern.compile("@(\\w+)").matcher(commentVo.getContent());
        while (matcher.find()) {
            String mentionedUser = matcher.group(1);
            String message = commentVo.getUsername() + " mentioned you in a comment!";

            org.example.stockifyims.entity.NotificationVo notification = new org.example.stockifyims.entity.NotificationVo();
            notification.setUsername(mentionedUser);
            notification.setMessage(message);
            notificationRepository.save(notification);

            simpMessagingTemplate.convertAndSend("/topic/notifications/" + mentionedUser, message);
        }
    }
}
