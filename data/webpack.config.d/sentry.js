{
    const path = require("path");

    const sentryCaptureFile = path.resolve(__dirname, "../../../../data/sentry/captureStub.js");

    config.resolve.alias = { ...config.resolve.alias, "sentry-capture": sentryCaptureFile };
}