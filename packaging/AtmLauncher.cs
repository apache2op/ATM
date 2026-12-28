using System;
using System.Diagnostics;
using System.IO;
using System.IO.Compression;
using System.Reflection;
using System.Windows.Forms;

/// <summary>
/// Single-file launcher for the ATM app image. On first run it extracts the embedded
/// app + bundled Java runtime to %LOCALAPPDATA%\DevBankATM\&lt;version&gt; and starts ATM.exe.
/// </summary>
internal static class AtmLauncher
{
    private const string AppVersion = "1.1.0";
    private const string ResourceName = "AtmApp.zip";

    [STAThread]
    private static int Main()
    {
        try
        {
            string appRoot = Path.Combine(
                Environment.GetFolderPath(Environment.SpecialFolder.LocalApplicationData),
                "DevBankATM", AppVersion);
            string exePath = Path.Combine(appRoot, "ATM.exe");
            string markerPath = Path.Combine(appRoot, ".ready");

            if (!File.Exists(markerPath) || !File.Exists(exePath))
            {
                PrepareDirectory(appRoot);
                ExtractBundledApp(appRoot);
                File.WriteAllText(markerPath, AppVersion);
            }

            ProcessStartInfo startInfo = new ProcessStartInfo(exePath);
            startInfo.WorkingDirectory = appRoot;
            startInfo.UseShellExecute = true;
            Process.Start(startInfo);
            return 0;
        }
        catch (Exception ex)
        {
            MessageBox.Show("Could not start the ATM application.\n\n" + ex.Message,
                "Dev Bank ATM", MessageBoxButtons.OK, MessageBoxIcon.Error);
            return 1;
        }
    }

    private static void PrepareDirectory(string appRoot)
    {
        if (Directory.Exists(appRoot))
        {
            try
            {
                Directory.Delete(appRoot, true);
            }
            catch (IOException)
            {
            }
            catch (UnauthorizedAccessException)
            {
            }
        }
        Directory.CreateDirectory(appRoot);
    }

    private static void ExtractBundledApp(string appRoot)
    {
        string fullRoot = Path.GetFullPath(appRoot) + Path.DirectorySeparatorChar;
        using (Stream resource = Assembly.GetExecutingAssembly().GetManifestResourceStream(ResourceName))
        {
            if (resource == null)
            {
                throw new InvalidOperationException("Embedded application package was not found.");
            }
            using (ZipArchive archive = new ZipArchive(resource, ZipArchiveMode.Read))
            {
                foreach (ZipArchiveEntry entry in archive.Entries)
                {
                    string entryName = entry.FullName.Replace('\\', '/');
                    string relative = entryName.Replace('/', Path.DirectorySeparatorChar);
                    string destination = Path.GetFullPath(Path.Combine(appRoot, relative));
                    if (!destination.StartsWith(fullRoot, StringComparison.OrdinalIgnoreCase))
                    {
                        continue;
                    }
                    if (entryName.EndsWith("/") || string.IsNullOrEmpty(entry.Name))
                    {
                        Directory.CreateDirectory(destination);
                        continue;
                    }
                    string parent = Path.GetDirectoryName(destination);
                    if (!Directory.Exists(parent))
                    {
                        Directory.CreateDirectory(parent);
                    }
                    using (Stream input = entry.Open())
                    using (FileStream output = File.Create(destination))
                    {
                        input.CopyTo(output);
                    }
                }
            }
        }
    }
}
