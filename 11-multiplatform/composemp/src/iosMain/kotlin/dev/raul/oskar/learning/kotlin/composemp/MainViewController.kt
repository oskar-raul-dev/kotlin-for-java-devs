package dev.raul.oskar.learning.kotlin.composemp

import androidx.compose.ui.window.ComposeUIViewController
import platform.UIKit.UIViewController

/**
 * El punto de entrada para iOS: una app de SwiftUI/UIKit muestra este `UIViewController` (framework `Portfolio`).
 * Desde Swift: `MainViewControllerKt.MainViewController()`.
 */
fun MainViewController(): UIViewController =
    ComposeUIViewController { App(PortfolioViewModel(samplePositions, PriceFeed(samplePrices))) }
