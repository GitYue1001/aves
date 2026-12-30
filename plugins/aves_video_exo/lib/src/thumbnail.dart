import 'dart:ui' as ui;

import 'package:aves_model/aves_model.dart';
import 'package:aves_video/aves_video.dart';

class ExoVideoThumbnailFetcher implements AvesVideoThumbnailFetcher {
  @override
  void init() {}

  @override
  set devicePixelRatio(double value) {}

  @override
  Duration getPreviewThumbnailTime(Duration duration) {
    return duration < const Duration(seconds: 15) ? Duration.zero : const Duration(seconds: 15);
  }

  @override
  Future<ui.ImageDescriptor?> getThumbnailDescriptor({
    required String uri,
    required String mimeType,
    required double targetExtentDip,
    required List<VideoThumbnailMethod> methods,
  }) async => null;
}
