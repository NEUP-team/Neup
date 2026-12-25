const path = require("path");
const webpack = require("webpack");

const sentryInitFile = path.resolve(__dirname, "../../../../composeApp/sentry/init.js");
const nodeModulesDir = path.resolve(__dirname, "../../node_modules");

config.resolve.modules.push(nodeModulesDir);
config.entry.main.unshift(sentryInitFile);
config.plugins.push(
    new webpack.DefinePlugin({
        SENTRY_DSN: JSON.stringify(process.env.SENTRY_DSN ?? ""),
        SENTRY_ENVIRONMENT: JSON.stringify(process.env.SENTRY_ENVIRONMENT ?? ""),
        SENTRY_RELEASE: JSON.stringify(process.env.SENTRY_RELEASE ?? "")
    })
);