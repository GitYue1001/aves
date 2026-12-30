import 'package:aves_video/aves_video.dart';

class ExoVideoMetadataFetcher implements AvesVideoMetadataFetcher {
  @override
  void init() {}

  @override
  Future<Map<String, Object?>> getMetadata({required String uri, required String mimeType}) async => {};

  @override
  Future<(int, int?)> computeSlowMotionFactorAndDuration({required String uri, required String mimeType}) async => (1, null);
}
