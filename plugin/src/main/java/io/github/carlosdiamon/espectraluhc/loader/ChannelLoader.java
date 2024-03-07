package io.github.carlosdiamon.espectraluhc.loader;

import io.github.carlosdiamon.espectraluhc.channel.ChannelManager;
import io.github.carlosdiamon.espectraluhc.channel.instance.SpectatorChannel;
import io.github.carlosdiamon.espectraluhc.channel.instance.StaffChannel;
import io.github.carlosdiamon.espectraluhc.channel.instance.TeamChannel;
import team.unnamed.inject.Inject;
import team.unnamed.inject.Injector;

public class ChannelLoader implements Loader {

	@Inject private ChannelManager channelManager;
	@Inject private Injector injector;
	@Override
	public void load() {
		channelManager.registerChannel(injector.getInstance(TeamChannel.class));
		channelManager.registerChannel(injector.getInstance(SpectatorChannel.class));
		channelManager.registerChannel(injector.getInstance(StaffChannel.class));
	}

}
