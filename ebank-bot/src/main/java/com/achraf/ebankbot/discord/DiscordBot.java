package com.achraf.ebankbot.discord;

import com.achraf.ebankbot.agents.EbankAIAgent;
import com.zgamelogic.discord.annotations.DiscordController;
import com.zgamelogic.discord.annotations.DiscordMapping;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;
import org.springframework.ai.chat.prompt.Prompt;

@DiscordController
public class DiscordBot {

    private final EbankAIAgent ebankAIAgent;

    public DiscordBot(EbankAIAgent ebankAIAgent) {
        this.ebankAIAgent = ebankAIAgent;
    }

    /**
     * Écoute les messages Discord et répond en isolant la mémoire par salon ({@code channelId}).
     *
     * @param event événement de réception de message JDA
     */
    @DiscordMapping
    public void perform(MessageReceivedEvent event) {
        if (event.getAuthor().isBot()) return;
        String query = event.getMessage().getContentRaw();
        String conversationId = "discord-" + event.getChannel().getId();
        String response = ebankAIAgent.chat(new Prompt(query), conversationId, "CLIENT", "");
        event.getChannel().sendMessage(response).queue();
    }
}
