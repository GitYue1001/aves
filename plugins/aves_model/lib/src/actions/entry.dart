enum EntryAction {
  info,
  addShortcut,
  copyToClipboard,
  delete,
  restore,
  convert,
  print,
  rename,
  copy,
  move,
  share,
  toggleFavourite,
  // raster
  rotateCCW,
  rotateCW,
  flip,
  // vector
  viewSource,
  // video
  lockViewer,
  videoCaptureFrame,
  videoSelectTracks,
  videoSetSpeed,
  videoABRepeat,
  videoToggleMute,
  videoSettings,
  videoTogglePlay,
  videoReplay10,
  videoSkip10,
  videoShowPreviousFrame,
  videoShowNextFrame,
  // external
  edit,
  open,
  openVideoPlayer,
  openMap,
  setAs,
  cast,
  // platform
  rotateScreen,
  // metadata
  editDate,
  editLocation,
  editTitleDescription,
  editRating,
  editTags,
  removeMetadata,
  exportMetadata,
  // metadata / GeoTIFF
  showGeoTiffOnMap,
  // metadata / motion photo
  convertMotionPhotoToStillImage,
  viewMotionPhotoVideo,
  // generic
  settings,
  debug,
}

class EntryActions {
  static const topLevel = <EntryAction>[
    .info,
    .share,
    .delete,
    .toggleFavourite,
    .rotateScreen,
  ];

  static const export = <EntryAction>[
    ...exportInternal,
    ...exportExternal,
  ];

  static const exportInternal = <EntryAction>[
  ];

  static const exportExternal = <EntryAction>[
    .open,
  ];

  static const pageActions = <EntryAction>{
    .videoToggleMute,
    ...videoPlayback,
  };

  static const orientationActions = <EntryAction>[
  ];

  static const trashed = <EntryAction>[
    .delete,
    .restore,
    .debug,
  ];

  static const video = <EntryAction>[
    .lockViewer,
    .videoToggleMute,
  ];

  static const videoPlayback = <EntryAction>[
    .videoReplay10,
    .videoTogglePlay,
    .videoSkip10,
  ];

  static const commonMetadataActions = <EntryAction>[
  ];

  static const formatSpecificMetadataActions = <EntryAction>[
    .viewMotionPhotoVideo,
  ];
}
