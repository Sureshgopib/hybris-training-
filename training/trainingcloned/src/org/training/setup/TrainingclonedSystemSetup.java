/*
 * Copyright (c) 2021 SAP SE or an SAP affiliate company. All rights reserved.
 */
package org.training.setup;

import static org.training.constants.TrainingclonedConstants.PLATFORM_LOGO_CODE;

import de.hybris.platform.core.initialization.SystemSetup;

import java.io.InputStream;

import org.training.constants.TrainingclonedConstants;
import org.training.service.TrainingclonedService;


@SystemSetup(extension = TrainingclonedConstants.EXTENSIONNAME)
public class TrainingclonedSystemSetup
{
	private final TrainingclonedService trainingclonedService;

	public TrainingclonedSystemSetup(final TrainingclonedService trainingclonedService)
	{
		this.trainingclonedService = trainingclonedService;
	}

	@SystemSetup(process = SystemSetup.Process.INIT, type = SystemSetup.Type.ESSENTIAL)
	public void createEssentialData()
	{
		trainingclonedService.createLogo(PLATFORM_LOGO_CODE);
	}

	private InputStream getImageStream()
	{
		return TrainingclonedSystemSetup.class.getResourceAsStream("/trainingcloned/sap-hybris-platform.png");
	}
}
