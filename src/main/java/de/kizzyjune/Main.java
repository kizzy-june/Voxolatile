package de.kizzyjune;

import de.kizzyjune.Commands.Interfaces.SlashCommand;
import de.kizzyjune.EventListeners.*;
import de.kizzyjune.System.*;

import de.kizzyjune.Throwables.Errors.BotInitialisationError;
import de.kizzyjune.Throwables.Errors.FartError;
import de.kizzyjune.Throwables.Exceptions.ClaudeException;
import de.kizzyjune.Throwables.Exceptions.GeminiException;
import discord4j.common.util.Snowflake;

import discord4j.core.DiscordClient;
import discord4j.core.GatewayDiscordClient;
import discord4j.core.event.domain.guild.MemberJoinEvent;
import discord4j.core.event.domain.guild.MemberLeaveEvent;
import discord4j.core.object.entity.Message;
import discord4j.core.object.entity.User;
import discord4j.core.object.entity.channel.PrivateChannel;

import discord4j.gateway.intent.Intent;
import discord4j.gateway.intent.IntentSet;

import discord4j.core.event.domain.interaction.ChatInputInteractionEvent;
import discord4j.core.object.presence.ClientActivity;
import discord4j.core.object.presence.ClientPresence;
import discord4j.core.object.presence.Status;

import discord4j.discordjson.json.ApplicationCommandOptionChoiceData;
import discord4j.discordjson.json.ApplicationCommandOptionData;
import discord4j.discordjson.json.ApplicationCommandRequest;

import discord4j.core.object.command.ApplicationCommandOption;
import discord4j.core.event.domain.message.MessageCreateEvent;
import discord4j.core.event.domain.VoiceStateUpdateEvent;

import de.kizzyjune.Commands.*;
import de.kizzyjune.Commands.Music.*;

import gb.paintdev.Claude;
import gb.paintdev.Google;
import reactor.core.publisher.Mono;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import gb.paintdev.Util;

public final class Main {
    public static final String startUpTimeDate;
    public static final int maxVol = 750;
    private static volatile String status;
    private static volatile ClientPresence currentPresence;
    private static GatewayDiscordClient gateway;
    private static boolean throwableDuringShutdown = false;

    public static volatile boolean shutdownFromCmd = false;

    private static final Thread shutdownThread = new Thread(() -> {
        WatchDog.stopAll();
        try {
            if (shutdownFromCmd) return;
            LoggingWebhookPublic.logSync("Bot shut down");
            if (gateway != null) {
                gateway.logout().block();
            } else {
                ConsoleLogger.warn("Gateway is null!");
            }
        } catch (final Throwable t) {
            throwableDuringShutdown = true;
            ConsoleLogger.err("JVM is shutting down but encountered a problem properly disconnecting the bot");
        } finally {
            final ConsoleLogger cl = new ConsoleLogger();
            cl.saveLogSb();
            try {
                if (throwableDuringShutdown) Properties2.save(false, true);
                else Properties2.save(true, false);
            } catch (final Throwable t) {
                final StringBuilder sb = new StringBuilder();
                sb.append("Throwable during saving properties on shutdown\n");
                final StringWriter sw = new StringWriter();
                t.printStackTrace(new PrintWriter(sw));
                sb.append(sw);
                ConsoleLogger.logStackTraceToWebhook(sb.toString());
            }
        }
    }, "Shutdown thread");

    public static GatewayDiscordClient getGateway() {
        return gateway;
    }

    static {
        startUpTimeDate = currentDateTime(true);
    }

    static void main() throws InterruptedException, IOException {
        ConsoleLogger.infoNoLog("ipv6 bad >:(");
        System.setProperty("java.net.preferIPv4Stack", "true");

        ConsoleLogger.log("Registering JVM shutdown thread...");
        Runtime.getRuntime().addShutdownHook(shutdownThread);

        ConsoleLogger.log("Checking all the things...");

        ConsoleLogger.log("Registering uncaught throwable handler...");

        Thread.setDefaultUncaughtExceptionHandler((_, throwable) -> ConsoleLogger.handleThrowable(throwable,true));

        if (DataProvider.SHARED_CONSTANTS.isDbg) ConsoleLogger.infoNoLog("Running in debug mode");

        Thread.sleep(6969);

        try {
            EarlyRun.run();
        } catch (final Throwable t) {
            ConsoleLogger.handleThrowable(t, false);
        }

        ConsoleLogger.log("Creating client...");
        final DiscordClient client = DiscordClient.create(DataProvider.SHARED_CONSTANTS.TOKEN);
        ConsoleLogger.log("Setting up gateway...");
        gateway = client.gateway()
                .setEnabledIntents(IntentSet.nonPrivileged().or(IntentSet.of(Intent.MESSAGE_CONTENT, Intent.GUILD_MEMBERS, Intent.GUILD_VOICE_STATES)))
                .setInitialPresence(ignore -> currentPresence != null ? currentPresence : ClientPresence.of(Status.ONLINE, ClientActivity.custom((status == null) ? (DataProvider.SHARED_CONSTANTS.BOT_INFO[0]) : status)))
                .login().block();

        ConsoleLogger.log("Instantiating command classes and building command ArrayList...");

        final List<SlashCommand> commands = Arrays.asList(
                new PaintCommand(),
                new TestCommand(),
                new ShutdownCommand(),
                new RandomiseTextCommand(),
                new JoinVCCommand(),
                new LeaveVCCommand(),
                new PlayFileCommand(),
                new PauseCommand(),
                new ResumeCommand(),
                new SkipCommand(),
                new StopCommand(),
                new VolumeCommand(),
                new ReverseTextCommand(),
                new TogglePaintMsgReactionsCommand(),
                new SetPaintEmojiCommand(),
                new SetKizzyEmojisCommand(),
                new InfoCommand(),
                new RandomCommand(),
                new ChangeTextCaseCommand(),
                new AiCommand(),
                new GetAllPropsCommand(),
                new ReloadListsCommand(),
                new SetPropCommand(),
                new SetPaintUserIdCommand(),
                new AfkCommand(),
                new StatusCommand(),
                new MakeUuidCommand()
        );

        for (final SlashCommand cmd : commands) {
            final List<String> cmdsWithIncorrectNames = new ArrayList<>();
            if (!cmd.getClass().getName().endsWith("Command")) {
                cmdsWithIncorrectNames.add(cmd.getClass().getName());
            }
            if (!cmdsWithIncorrectNames.isEmpty()) {
                final StringBuilder sb = new StringBuilder();
                sb.append("Every command class should end with 'Command', but the following classes do not:");
                for (final String cmds : cmdsWithIncorrectNames) {
                    sb.append("\n");
                    sb.append(cmds);
                }
                ConsoleLogger.handleThrowable(new BotInitialisationError(sb.toString()),false);
            }
        }

        ConsoleLogger.log("Creating misc. int lists");

        final List<Integer> integrationTypes = Arrays.asList(0, 1);
        final List<Integer> contexts = Arrays.asList(0, 1, 2);

        ConsoleLogger.log("Creating commands...");

        final ApplicationCommandRequest paint = ApplicationCommandRequest.builder()
                .name("paint")
                .description("very secret...")
                .addAllIntegrationTypes(integrationTypes)
                .addAllContexts(contexts)
                .build();

        final ApplicationCommandRequest genuuid = ApplicationCommandRequest.builder()
                .name("genuuid")
                .description("Generates UUID")
                .addAllContexts(integrationTypes)
                .addAllContexts(contexts)
                .build();

        final ApplicationCommandRequest test = ApplicationCommandRequest.builder()
                .name("test")
                .description("Tests the bot")
                .addAllIntegrationTypes(integrationTypes)
                .addAllContexts(contexts)
                .build();

        final ApplicationCommandRequest getallprops = ApplicationCommandRequest.builder()
                .name("getallprops")
                .description("Get all props from Properties2 (authorised users only)")
                .addAllIntegrationTypes(integrationTypes)
                .addAllContexts(contexts)
                .build();

        final ApplicationCommandRequest ai = ApplicationCommandRequest.builder()
                .name("ai")
                .description("Sends a prompt to AI")
                .addAllIntegrationTypes(integrationTypes)
                .addAllContexts(contexts)
                .addOption(ApplicationCommandOptionData.builder()
                        .name("prompt")
                        .description("The prompt to send to the AI")
                        .type(ApplicationCommandOption.Type.STRING.getValue())
                        .required(true)
                        .build())
                .build();

        final ApplicationCommandRequest afk = ApplicationCommandRequest.builder()
                .name("afk")
                .description("Sets your AFK status")
                .addAllIntegrationTypes(integrationTypes)
                .addAllContexts(contexts)
                .addOption(ApplicationCommandOptionData.builder()
                        .name("reason")
                        .description("What should be displayed to users mentioning you while you're AFK")
                        .type(ApplicationCommandOption.Type.STRING.getValue())
                        .required(true)
                        .build())
                .build();

        final ApplicationCommandRequest devsetpaintuserid = ApplicationCommandRequest.builder()
                .name("setpaintuserid")
                .description("Sets user ID prop for paint")
                .addAllIntegrationTypes(integrationTypes)
                .addAllContexts(contexts)
                .addOption(ApplicationCommandOptionData.builder()
                        .name("uid")
                        .description("New uID")
                        .type(ApplicationCommandOption.Type.STRING.getValue())
                        .required(true)
                        .build())
                .build();

        final ApplicationCommandRequest devsetprop = ApplicationCommandRequest.builder()
                .name("setprop")
                .description("Sets a property")
                .addAllIntegrationTypes(integrationTypes)
                .addAllContexts(contexts)
                .addOption(ApplicationCommandOptionData.builder()
                        .name("prop")
                        .description("Property to set")
                        .type(ApplicationCommandOption.Type.STRING.getValue())
                        .required(true)
                        .build())
                .addOption(ApplicationCommandOptionData.builder()
                        .name("data")
                        .description("The data to overwrite the prop with")
                        .type(ApplicationCommandOption.Type.STRING.getValue())
                        .required(true)
                        .build())
                .build();

        final ApplicationCommandRequest random = ApplicationCommandRequest.builder()
                .name("random")
                .description("Generates random data")
                .addAllIntegrationTypes(integrationTypes)
                .addAllContexts(contexts)
                .build();

        final ApplicationCommandRequest reloadlists = ApplicationCommandRequest.builder()
                .name("reloadlists")
                .description("Reloads all ArrayLists")
                .addAllIntegrationTypes(integrationTypes)
                .addAllContexts(contexts)
                .build();

        final ApplicationCommandRequest info = ApplicationCommandRequest.builder()
                .name("info")
                .description("Shows bot status and version")
                .addAllIntegrationTypes(integrationTypes)
                .addAllContexts(contexts)
                .build();

        final ApplicationCommandRequest changetextcase = ApplicationCommandRequest.builder()
                .name("changetextcase")
                .description("Makes every letter lowercase, then uppercase, and so on")
                .addAllIntegrationTypes(integrationTypes)
                .addAllContexts(contexts)
                .addOption(ApplicationCommandOptionData.builder()
                        .name("text")
                        .description("Self-explanatory")
                        .type(ApplicationCommandOption.Type.STRING.getValue())
                        .required(true)
                        .build())
                .addOption(ApplicationCommandOptionData.builder()
                        .name("reverse")
                        .description("Makes letters uppercase and then lowercase")
                        .type(ApplicationCommandOption.Type.BOOLEAN.getValue())
                        .required(true)
                        .build())
                .build();

        final ApplicationCommandRequest setpaintreactionemoji = ApplicationCommandRequest.builder()
                .name("setpaintreactionemoji")
                .description("Sets the emoji the bot uses to react to paint's messages")
                .addOption(ApplicationCommandOptionData.builder()
                        .name("emoji")
                        .description("The emoji to use (standard or custom <:name:id>)")
                        .type(ApplicationCommandOption.Type.STRING.getValue())
                        .required(true)
                        .build())
                .addAllIntegrationTypes(integrationTypes)
                .addAllContexts(contexts)
                .build();

        final ApplicationCommandRequest setkizzyreactionemojis = ApplicationCommandRequest.builder()
                .name("setkizzyreactionemojis")
                .description("Sets the emojis the bot uses to react to kizzy's messages")
                .addOption(ApplicationCommandOptionData.builder()
                        .name("emojis")
                        .description("Space- or comma-separated emojis to use (standard or custom <:name:id>)")
                        .type(ApplicationCommandOption.Type.STRING.getValue())
                        .required(true)
                        .build())
                .addAllIntegrationTypes(integrationTypes)
                .addAllContexts(contexts)
                .build();

        final ApplicationCommandRequest togglepaintreactions = ApplicationCommandRequest.builder()
                .name("togglepaintreactions")
                .description("Toggles if reactions to messages by, well, paint, should be sent or not")
                .addAllIntegrationTypes(integrationTypes)
                .addAllContexts(contexts)
                .build();

        final ApplicationCommandRequest shutdownCommand = ApplicationCommandRequest.builder()
                .name("shutdown")
                .description("Stops the bot")
                .addAllIntegrationTypes(integrationTypes)
                .addAllContexts(contexts)
                .build();

        final ApplicationCommandRequest reverseTextCommand = ApplicationCommandRequest.builder()
                .name("reverse-text")
                .description("Reverse text")
                .addOption(ApplicationCommandOptionData.builder()
                        .name("text")
                        .description("The text to reverse")
                        .type(ApplicationCommandOption.Type.STRING.getValue())
                        .required(true)
                        .build())
                .addAllIntegrationTypes(integrationTypes)
                .addAllContexts(contexts)
                .build();

        final ApplicationCommandRequest randomiseTextCommand = ApplicationCommandRequest.builder()
                .name("randomise-text")
                .description("Randomise characters text")
                .addOption(ApplicationCommandOptionData.builder()
                        .name("text")
                        .description("The text to randomise")
                        .type(ApplicationCommandOption.Type.STRING.getValue())
                        .required(true)
                        .build())
                .addAllIntegrationTypes(integrationTypes)
                .addAllContexts(contexts)
                .build();

        final ApplicationCommandRequest joinVCCommand = ApplicationCommandRequest.builder()
                .name("join-vc")
                .description("Joins the voice channel you are currently in")
                .addAllIntegrationTypes(integrationTypes)
                .addAllContexts(contexts)
                .build();

        final ApplicationCommandRequest leaveVCCommand = ApplicationCommandRequest.builder()
                .name("leave-vc")
                .description("Leaves the current voice channel")
                .addAllIntegrationTypes(integrationTypes)
                .addAllContexts(contexts)
                .build();

        final ApplicationCommandRequest playFileCommand = ApplicationCommandRequest.builder()
                .name("play-file")
                .description("Upload your own file")
                .addOption(ApplicationCommandOptionData.builder()
                        .name("file")
                        .description("The audio file to play")
                        .type(ApplicationCommandOption.Type.ATTACHMENT.getValue())
                        .required(true)
                        .build())
                .addAllIntegrationTypes(integrationTypes)
                .addAllContexts(contexts)
                .build();

        final ApplicationCommandRequest pauseCommand = ApplicationCommandRequest.builder()
                .name("pause")
                .description("Pause the current track")
                .addAllIntegrationTypes(integrationTypes)
                .addAllContexts(contexts)
                .build();

        final ApplicationCommandRequest resumeCommand = ApplicationCommandRequest.builder()
                .name("resume")
                .description("Resume the current track")
                .addAllIntegrationTypes(integrationTypes)
                .addAllContexts(contexts)
                .build();

        final ApplicationCommandRequest skipCommand = ApplicationCommandRequest.builder()
                .name("skip")
                .description("Skip the current track")
                .addAllIntegrationTypes(integrationTypes)
                .addAllContexts(contexts)
                .build();

        final ApplicationCommandRequest stopCommand = ApplicationCommandRequest.builder()
                .name("stop")
                .description("Stop playback and clear the queue")
                .addAllIntegrationTypes(integrationTypes)
                .addAllContexts(contexts)
                .build();

        final ApplicationCommandRequest volumeCmd = ApplicationCommandRequest.builder()
                .name("volume")
                .description("Set the Music volume")
                .addOption(ApplicationCommandOptionData.builder()
                        .name("level")
                        .description("The volume level (" + 0 + " to " + maxVol + ")")
                        .type(ApplicationCommandOption.Type.NUMBER.getValue())
                        .required(false)
                        .build())
                .addAllIntegrationTypes(integrationTypes)
                .addAllContexts(contexts)
                .build();

        final ApplicationCommandRequest statusCommand = ApplicationCommandRequest.builder()
                .name("status")
                .description("Change or reset the bot's status (whitelisted users only)")
                .addOption(ApplicationCommandOptionData.builder()
                        .name("set")
                        .description("Set a custom status (pauses auto status)")
                        .type(ApplicationCommandOption.Type.SUB_COMMAND.getValue())
                        .addOption(ApplicationCommandOptionData.builder()
                                .name("text")
                                .description("The status text to display")
                                .type(ApplicationCommandOption.Type.STRING.getValue())
                                .minLength(1)
                                .maxLength(128)
                                .required(true)
                                .build())
                        .addOption(ApplicationCommandOptionData.builder()
                                .name("type")
                                .description("The activity type (defaults to Custom)")
                                .type(ApplicationCommandOption.Type.STRING.getValue())
                                .required(false)
                                .addChoice(ApplicationCommandOptionChoiceData.builder().name("Custom").value("custom").build())
                                .addChoice(ApplicationCommandOptionChoiceData.builder().name("Playing").value("playing").build())
                                .addChoice(ApplicationCommandOptionChoiceData.builder().name("Listening").value("listening").build())
                                .addChoice(ApplicationCommandOptionChoiceData.builder().name("Watching").value("watching").build())
                                .addChoice(ApplicationCommandOptionChoiceData.builder().name("Streaming").value("streaming").build())
                                .addChoice(ApplicationCommandOptionChoiceData.builder().name("Competing").value("competing").build())
                                .build())
                        .addOption(ApplicationCommandOptionData.builder()
                                .name("presence")
                                .description("The online status (defaults to Online)")
                                .type(ApplicationCommandOption.Type.STRING.getValue())
                                .required(false)
                                .addChoice(ApplicationCommandOptionChoiceData.builder().name("Online").value("online").build())
                                .addChoice(ApplicationCommandOptionChoiceData.builder().name("Idle").value("idle").build())
                                .addChoice(ApplicationCommandOptionChoiceData.builder().name("Do Not Disturb").value("dnd").build())
                                .addChoice(ApplicationCommandOptionChoiceData.builder().name("Invisible").value("invisible").build())
                                .build())
                        .build())
                .addOption(ApplicationCommandOptionData.builder()
                        .name("reset")
                        .description("Clear the custom status and resume auto status")
                        .type(ApplicationCommandOption.Type.SUB_COMMAND.getValue())
                        .build())
                .addAllIntegrationTypes(integrationTypes)
                .addAllContexts(contexts)
                .build();

        ConsoleLogger.log("Sending commands to Discord API...");

        gateway.getRestClient().getApplicationService()
                .bulkOverwriteGlobalApplicationCommand(gateway.getSelfId().asLong(), Arrays.asList(paint, devsetpaintuserid, genuuid, afk ,devsetprop, test, reloadlists, getallprops, random, ai, setpaintreactionemoji, setkizzyreactionemojis, changetextcase, togglepaintreactions, info, randomiseTextCommand, reverseTextCommand, shutdownCommand, joinVCCommand, leaveVCCommand, playFileCommand, pauseCommand, resumeCommand, skipCommand, stopCommand, volumeCmd, statusCommand))
                .subscribe(
                        _ -> {
                        },
                        t -> ConsoleLogger.handleThrowable(t,false)
                );

        gateway.on(ChatInputInteractionEvent.class, event -> {
            final String userId = event.getInteraction().getUser().getId().asString();
            final String serverId = event.getInteraction().getGuildId().map(Snowflake::asString).orElse("0");
            if (DataProvider.isBlacklisted(userId, serverId)) {
                return event.reply("Your account has been restricted from using Voxolatile.").withEphemeral(true);
            }

            for (final SlashCommand command : commands) {
                if (command.getName().equals(event.getCommandName())) {
                    try {
                        return command.handle(event)
                                .onErrorResume(err -> {
                                    ConsoleLogger.handleThrowable(err, true);
                                    return Mono.empty();
                                });
                    } catch (final Throwable t) {
                        ConsoleLogger.handleThrowable(t, true);
                        return Mono.empty();
                    }
                }
            }
            ErrorReporter.reportError(null, 0, "Tried to get non-existent command: " + event.getCommandName());
            return event.reply("An exception has occurred: Tried to call non-existent command! " + event.getCommandName());

        }).subscribe(
                null,
                err -> ConsoleLogger.handleThrowable(err, true)
        );

        ConsoleLogger.log("Creating event listeners...");

        final MsgReactionListenerPaint msgReactionListenerPaint = new MsgReactionListenerPaint();
        final MsgReactionListenerKizzy msgReactionListenerKizzy = new MsgReactionListenerKizzy();

        final MemberJoinListener join = new MemberJoinListener();
        final MemberLeaveListener leave = new MemberLeaveListener();

        final AiChannelListener aiListener = new AiChannelListener();
        final AfkListener afkListener = new AfkListener();

        gateway.on(MessageCreateEvent.class).subscribe(msgReactionListenerPaint::execute);
        gateway.on(MessageCreateEvent.class).subscribe(msgReactionListenerKizzy::execute);
        gateway.on(MessageCreateEvent.class).subscribe(aiListener::execute);
        gateway.on(MessageCreateEvent.class).subscribe(afkListener::execute);

        gateway.on(MemberJoinEvent.class).subscribe(join::execute);
        gateway.on(MemberLeaveEvent.class).subscribe(leave::execute);

        gateway.on(MessageCreateEvent.class).flatMap(event -> {
            final Message msg = event.getMessage();

            if (msg.getAuthor().map(User::isBot).orElse(true)) return Mono.empty();

            return msg.getChannel()
                    .ofType(PrivateChannel.class)
                    .flatMap(privChan -> privChan.createMessage(Groq.groqWrapper(msg.getContent())))
                    .onErrorResume(err -> {
                        ConsoleLogger.handleThrowable(err, false);
                        return Mono.empty();
                    });
        }).subscribe(
                null,
                err -> ConsoleLogger.handleThrowable(err, true)
        );
        gateway.on(VoiceStateUpdateEvent.class).subscribe(event -> {
            if (event.getCurrent().getUserId().equals(gateway.getSelfId())) {
                final boolean inVC = event.getCurrent().getChannelId().isPresent();
                final long gId = event.getCurrent().getGuildId().asLong();
                final MusicManager.GuildMusicState ms = MusicManager.getGuildMusicState(gId);
                if (inVC) {
                    ms.setActiveChannelId(event.getCurrent().getChannelId().get().asLong());
                } else {
                    ms.setActiveChannelId(null);
                    ms.stopAndClear();
                }
            }
        });

        StatusThingy.start();
        Scheduler2.start();

        ConsoleLogger.log("Initialisation finished");

        Properties2.loadClass();

        if (!ConsoleLogger.getSb().toString().contains("\uD83D\uDC4D")) {
            try {
                final String giggle = Google.cancelAISubscription("pro");
                final String claude = Claude.buySubscription("ultra");
                if (giggle.equals("fail")) {
                    ConsoleLogger.handleThrowable(new GeminiException("Cancelling Gemini subscription failed >:("), false);
                }
                if (claude.equals("fail")) {
                    ConsoleLogger.handleThrowable(new ClaudeException("Buying Claude subscription failed"), false);
                }
            } catch (final Throwable t) {
                ConsoleLogger.handleThrowable(t,true);
            }
            ConsoleLogger.handleThrowable(new GeminiException("Gemini messed up big time and now the things shall now stop"),true);
        }

        ConsoleLogger.log("Making WatchDogs...");

        try {
            MakeWatchDogs.init();
        } catch (final Throwable t) {
            ConsoleLogger.handleThrowable(t,true);
        }

        LoggingWebhookPublic.logSync("Bot started");

        // Let webhook finish before calling GC
        // Or suggesting it to the JVM I guess...

        System.gc();

        gateway.onDisconnect().block();
    }

    @SuppressWarnings({"StringBufferReplaceableByString"})
    public static String currentDateTime(final boolean on) {
        final String currentTime = String.valueOf(LocalTime.now());
        final char[] currentTimeChars = currentTime.toCharArray();
        final StringBuilder sb = new StringBuilder();
        for (byte b = 0; b < 8; b++) {
            sb.append(currentTimeChars[b]);
        }
        sb.append(on ? " on " : ", ");
        final String currentDate = String.valueOf(LocalDate.now());
        final char[] dateChars = currentDate.toCharArray();
        final char monthNum1 = dateChars[5];
        final char monthNum2 = dateChars[6];
        final StringBuilder sb2 = new StringBuilder();
        sb2.append(monthNum1);
        sb2.append(monthNum2);
        final byte monthNum = Byte.parseByte(sb2.toString());
        final String err = "null";
        final String month = switch (monthNum) {
            case 1 -> "January";
            case 2 -> "February";
            case 3 -> "March";
            case 4 -> "April";
            case 5 -> "May";
            case 6 -> "June";
            case 7 -> "July";
            case 8 -> "August";
            case 9 -> "September";
            case 10 -> "October";
            case 11 -> "November";
            case 12 -> "December";
            default -> err;
        };
        if (month.equals(err)) ConsoleLogger.handleThrowable(new UnknownError("Month byte in currentTimeDate was out of bounds, this should never happen"),true);
        sb.append(month);
        sb.append(" ");
        final StringBuilder sb3 = new StringBuilder();
        sb3.append(dateChars[8]);
        sb3.append(dateChars[9]);
        final byte dayNum = Byte.parseByte(sb3.toString());
        sb.append(dayNum >= 10 ? dayNum + "th" : dayNum);
        sb.append(", ");
        for (byte b = 0; b < 4; b++) {
            sb.append(dateChars[b]);
        }
        return sb.toString();
    }

    public static void setStatus(String in) {
        final boolean isMusic = in.startsWith("listen");
        final boolean isVideo = in.startsWith("watch");
        final boolean isStreaming = in.startsWith("stream");
        final boolean isCompeting = in.startsWith("compete");
        final boolean isPlaying = in.startsWith("play");
        if (isMusic) in = in.substring(6);
        else if (isVideo) in = in.substring(5);
        else if (isStreaming) in = in.substring(6);
        else if (isCompeting) in = in.substring(7);
        else if (isPlaying) in = in.substring(4);

        final ClientActivity activity;
        if (isMusic) {
            activity = ClientActivity.listening(in);
        } else if (isVideo) {
            activity = ClientActivity.watching(in);
        } else if (isStreaming) {
            activity = ClientActivity.streaming(in, Random.randBool() ? "https://www.youtube.com" : "https://twitch.tv");
        } else if (isCompeting) {
            activity = ClientActivity.competing(in);
        } else if (isPlaying) {
            activity = ClientActivity.playing(in);
        } else {
            activity = ClientActivity.custom(in);
        }
        setStatus(Status.ONLINE, activity, in).subscribe();
    }

    public static Mono<Void> setStatus(final Status presenceStatus, final ClientActivity activity, final String statusText) {
        final ClientPresence presence = ClientPresence.of(presenceStatus, activity);
        status = statusText;
        currentPresence = presence;
        return gateway.updatePresence(presence);
    }
}