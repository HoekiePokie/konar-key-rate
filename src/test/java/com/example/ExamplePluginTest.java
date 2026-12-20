package com.example;

import com.konarkeys.KonarKeysPlugin;
import net.runelite.client.RuneLite;
import net.runelite.client.externalplugins.ExternalPluginManager;

public class ExamplePluginTest
{
	public static void main(String[] args) throws Exception
	{
		ExternalPluginManager.loadBuiltin(KonarKeysPlugin.class);
		RuneLite.main(args);
	}
}
