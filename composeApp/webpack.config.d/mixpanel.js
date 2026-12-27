{
    const path = require("path");
    const webpack = require("webpack");

    const mixpanelInitFile = path.resolve(__dirname, "../../../../composeApp/mixpanel/init.js");
    const nodeModulesDir = path.resolve(__dirname, "../../node_modules");

    config.resolve.modules.push(nodeModulesDir);
    config.resolve.alias = { ...config.resolve.alias, "mixpanel-init": mixpanelInitFile };
    config.plugins.push(
        new webpack.DefinePlugin({
            MIXPANEL_TOKEN: JSON.stringify(process.env.MIXPANEL_TOKEN ?? "")
        })
    );
}